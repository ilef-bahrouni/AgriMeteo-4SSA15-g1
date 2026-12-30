#!/usr/bin/env python3
"""Test de bout en bout d'AgriMeteo, uniquement a travers la Gateway.

Usage (tous les services demarres) :
    GATEWAY_CLIENT_SECRET=... DEMO_ADMIN_PASSWORD=... DEMO_USER_PASSWORD=... python tests/e2e_test.py
"""
import json
import os
import sys
import time
import urllib.error
import urllib.parse
import urllib.request

GATEWAY = os.getenv("GATEWAY_URL", "http://localhost:8095")
KEYCLOAK = os.getenv("KEYCLOAK_URL", "http://localhost:8180")
results = []


def token(username, password):
    data = urllib.parse.urlencode({
        "grant_type": "password", "client_id": "apiGateway",
        "client_secret": os.environ["GATEWAY_CLIENT_SECRET"],
        "username": username, "password": password}).encode()
    url = KEYCLOAK + "/realms/agrimeteo/protocol/openid-connect/token"
    with urllib.request.urlopen(url, data) as response:
        return json.load(response)["access_token"]


def call(method, path, auth=None, body=None):
    request = urllib.request.Request(GATEWAY + path, method=method)
    if auth:
        request.add_header("Authorization", "Bearer " + auth)
    data = None
    if body is not None:
        request.add_header("Content-Type", "application/json")
        data = json.dumps(body).encode()
    try:
        with urllib.request.urlopen(request, data, timeout=20) as response:
            text = response.read().decode()
            return response.status, json.loads(text) if text else None
    except urllib.error.HTTPError as error:
        text = error.read().decode()
        try:
            return error.code, json.loads(text)
        except ValueError:
            return error.code, text


def check(name, condition, detail=""):
    results.append(bool(condition))
    print(("OK    " if condition else "ECHEC ") + name + ("" if condition else "  -> " + str(detail)[:400]))


def expect(name, status, method, path, auth=None, body=None):
    code, answer = call(method, path, auth, body)
    check(f"{name} [{method} {path} -> {status}]", code == status, (code, answer))
    return answer


def wait_for(name, read, seconds=45):
    value = None
    for _ in range(seconds):
        value = read()
        if value:
            break
        time.sleep(1)
    check(name, value, "rien apres %s s" % seconds)
    return value


def crud(label, path, auth, body, change, reader=None):
    created = expect(f"{label} : creer", 201, "POST", path, auth, body) or {}
    item = f"{path}/{created.get('id')}"
    expect(f"{label} : lister", 200, "GET", path, reader or auth)
    expect(f"{label} : lire", 200, "GET", item, reader or auth)
    updated = expect(f"{label} : modifier", 200, "PUT", item, auth, {**body, **change}) or {}
    key, value = next(iter(change.items()))
    check(f"{label} : modification enregistree", updated.get(key) == value, updated)
    return item


ahmed = token("ahmed", os.environ["DEMO_ADMIN_PASSWORD"])
amine = token("amine", os.environ["DEMO_USER_PASSWORD"])

print("\n--- Securite ---")
expect("sans token", 401, "GET", "/api/parcels")
expect("mauvais token", 401, "GET", "/api/parcels", "abc.def.ghi")
expect("role insuffisant", 403, "GET", "/api/users", amine)
expect("administrateur", 200, "GET", "/api/users", ahmed)

print("\n--- User ---")
me = expect("profil cree a la premiere connexion", 200, "GET", "/api/users/me", amine)
suffix = str(int(time.time()))
user = crud("Utilisateur", "/api/users", ahmed,
            {"username": "test" + suffix, "email": f"t{suffix}@test.tn", "fullName": "Test"}, {"region": "Beja"})
expect("Utilisateur : supprimer", 204, "DELETE", user, ahmed)

print("\n--- Chaine d'evenements : Field -> Weather -> Pest -> Irrigation -> Notification ---")
parcel_body = {"name": "Parcelle " + suffix, "location": "Beja", "latitude": 36.73, "longitude": 9.18,
               "surfaceHectares": 3.5, "soilType": "ARGILEUX", "cropType": "TOMATE"}
parcel = expect("creer une parcelle", 201, "POST", "/api/parcels", amine, parcel_body)
fid = parcel["id"]
check("la parcelle appartient a l'utilisateur connecte", parcel["ownerId"] == "amine", parcel)


def of_field(path):
    code, answer = call("GET", path, amine)
    return [x for x in answer if x.get("fieldId") == fid] if code == 200 else None


weather = wait_for("Weather a consomme FieldConfigured", lambda: call("GET", f"/api/weather/fields/{fid}/history", amine)[1]
                   if call("GET", f"/api/weather/fields/{fid}/history", amine)[0] == 200 else None)
print("      source meteo :", weather[0]["source"] if weather else "?")
wait_for("Pest a consomme FieldWeatherUpdated", lambda: of_field("/api/pests/risks"))
recommendation = wait_for("Irrigation a consomme PestRiskAssessed", lambda: of_field("/api/irrigation/recommendations"))
wait_for("Notification a consomme AlertReadyToSend", lambda: of_field("/api/notifications"))
wait_for("Irrigation a recu NotificationSent",
         lambda: [r for r in of_field("/api/irrigation/recommendations") or [] if r["notified"]])
expect("previsions de la parcelle", 200, "GET", f"/api/weather/fields/{fid}/forecast", amine)

print("\n--- Field ---")
expect("parcelle : modifier", 200, "PUT", f"/api/parcels/{fid}", amine, {**parcel_body, "surfaceHectares": 4})
expect("parcelle : donnees invalides", 400, "POST", "/api/parcels", amine, {"name": ""})
expect("parcelle : introuvable", 404, "GET", "/api/parcels/inconnue", amine)
other = expect("parcelle de l'admin", 201, "POST", "/api/parcels", ahmed, parcel_body)
expect("parcelle d'un autre utilisateur interdite", 403, "GET", f"/api/parcels/{other['id']}", amine)
expect("route statique", 200, "GET", "/static/api/parcels", amine)

print("\n--- Sensor (OpenFeign vers Field) ---")
expect("capteur sur une parcelle inexistante", 404, "POST", "/api/sensors", amine,
       {"code": "X" + suffix, "type": "HUMIDITE_SOL", "fieldId": "inconnue"})
expect("capteur sur la parcelle d'un autre", 403, "POST", "/api/sensors", amine,
       {"code": "Y" + suffix, "type": "HUMIDITE_SOL", "fieldId": other["id"]})
sensor_body = {"code": "HUM-" + suffix, "type": "HUMIDITE_SOL", "fieldId": fid}
sensor = crud("Capteur", "/api/sensors", amine, sensor_body, {"installedAt": "2026-12-01"})
expect("code de capteur deja utilise", 409, "POST", "/api/sensors", amine, sensor_body)
expect("mesure de sol sec", 201, "POST", sensor + "/measurements", amine, {"value": 12.0})
wait_for("sol sec : recommandation declenchee par le capteur",
         lambda: [r for r in of_field("/api/irrigation/recommendations") or [] if r["origin"] == "CAPTEUR"])
expect("historique des mesures", 200, "GET", f"/api/measurements/history?fieldId={fid}", amine)
expect("capteur en panne", 200, "PUT", sensor, amine, {**sensor_body, "status": "EN_PANNE"})
expect("mesure refusee si le capteur est en panne", 409, "POST", sensor + "/measurements", amine, {"value": 20})
wait_for("notification de panne du capteur",
         lambda: [n for n in of_field("/api/notifications") or [] if n["type"] == "SENSOR_ALERT"])
expect("capteur remis en service", 200, "PUT", sensor, amine, {**sensor_body, "status": "ACTIF"})

print("\n--- Irrigation ---")
generated = expect("recommandation immediate (OpenFeign vers Field et Sensor)", 201, "POST",
                   f"/api/irrigation/recommendations/generate/{fid}", amine)
check("elle tient compte du sol sec", generated and "Sol sec" in generated.get("description", ""), generated)
plan = crud("Plan", "/api/irrigation/plans", amine,
            {"fieldId": fid, "startDate": "2027-01-02T06:00:00", "endDate": "2027-01-02T08:00:00",
             "waterQuantity": 12.0, "recommendationId": generated["id"]}, {"waterQuantity": 15.0})
record = crud("Releve", "/api/irrigation/records", amine,
              {"irrigationPlanId": int(plan.rsplit("/", 1)[1]), "irrigationDate": "2027-01-02T06:00:00",
               "waterQuantity": 14.0, "duration": 45.0}, {"notes": "termine"})
system = crud("Systeme", "/api/irrigation/systems", amine,
              {"fieldId": fid, "systemName": "Goutte a goutte", "irrigationMethod": "DRIP"}, {"efficiency": 0.9})
rule = crud("Regle", "/api/irrigation/rules", ahmed,
            {"name": "Test", "soilMoistureThreshold": 25.0, "active": False}, {"description": "essai"}, amine)
need = crud("Besoin en eau", "/api/irrigation/crop-requirements", ahmed,
            {"cropType": "TEST" + suffix, "waterRequirementPerDay": 3}, {"growthStage": "FLORAISON"}, amine)
expect("regle : modification reservee a l'admin", 403, "DELETE", rule, amine)

print("\n--- Pest ---")
pest_type = crud("Ravageur", "/api/pests/types", ahmed,
                 {"name": "Test " + suffix, "minTemperature": -20.0, "maxTemperature": 55.0, "minHumidity": 0.0,
                  "recommendedTreatment": "Aucun"}, {"description": "essai"}, amine)
observation = crud("Observation", "/api/pests/observations", amine,
                   {"fieldId": fid, "pestTypeId": int(pest_type.rsplit("/", 1)[1]), "severity": "HIGH"}, {"notes": "vu"})
treatment = crud("Traitement", "/api/pests/treatments", amine,
                 {"fieldId": fid, "product": "Soufre", "sprayDate": time.strftime("%Y-%m-%dT%H:%M:%S"),
                  "waitingHours": 48}, {"status": "DONE"})
before = len(of_field("/api/irrigation/recommendations") or [])
expect("actualiser la meteo", 200, "POST", f"/api/weather/fields/{fid}/refresh", amine)
wait_for("risque HIGH apres une observation recente",
         lambda: [r for r in of_field("/api/pests/risks") or [] if r["riskLevel"] == "HIGH"])
wait_for("nouvelle recommandation apres l'actualisation",
         lambda: len(of_field("/api/irrigation/recommendations") or []) > before)

print("\n--- Weather ---")
manual = crud("Releve meteo", "/api/weather", ahmed,
              {"localisation": "Beja", "temperature": 21.0, "humidite": 60.0, "vitesseVent": 8.0,
               "description": "Test"}, {"temperature": 22.0})
expect("dernier releve d'une localisation", 200, "GET", "/api/weather/current?localisation=Beja", amine)

print("\n--- Notification ---")
notice = crud("Notification", "/api/notifications", ahmed,
              {"userId": "amine", "title": "Test", "message": "Bonjour", "type": "WEATHER_ALERT"}, {"title": "Test 2"}, amine)
read = expect("marquer comme lue", 200, "PATCH", notice + "/read", amine)
check("statut READ enregistre", read and read["status"] == "READ", read)
expect("preferences", 200, "GET", "/api/notifications/preferences/amine", amine)

print("\n--- Suppressions ---")
for path, auth in ((record, amine), (plan, amine), (system, amine), (rule, ahmed), (need, ahmed), (observation, amine),
                   (treatment, amine), (pest_type, ahmed), (manual, ahmed), (notice, amine), (sensor, amine),
                   (f"/api/parcels/{fid}", amine), (f"/api/parcels/{other['id']}", ahmed)):
    expect("supprimer", 204, "DELETE", path, auth)
expect("la parcelle supprimee est introuvable", 404, "GET", f"/api/parcels/{fid}", amine)

print("\n--- Documentation OpenAPI via la Gateway ---")
for name in ("field-management", "weather", "pest", "irrigation", "notification", "sensor", "user"):
    expect("contrat " + name, 200, "GET", f"/{name}/v3/api-docs")

print(f"\n{sum(results)} verifications reussies sur {len(results)}")
sys.exit(0 if all(results) else 1)
