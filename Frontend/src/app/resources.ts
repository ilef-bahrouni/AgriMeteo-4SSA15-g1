import { Row } from './api';

export interface Field {
  name: string;
  label: string;
  type?: 'text' | 'textarea' | 'number' | 'date' | 'datetime-local' | 'select' | 'checkbox' | 'email';
  required?: boolean;
  min?: number;
  max?: number;
  options?: { value: string; label: string }[];
  /** Liste chargee depuis un autre service (ex. les parcelles). */
  from?: { path: string; label: (row: Row) => string; numeric?: boolean };
  initial?: unknown;
}

export interface Action {
  label: string;
  method: 'POST' | 'PATCH';
  path: (row: Row) => string;
  when?: (row: Row) => boolean;
  done: string;
}

export interface Resource {
  key: string;
  service: string;
  title: string;
  one: string;
  path: string;
  columns: { name: string; label: string }[];
  fields: Field[];
  /** Creation, modification ou suppression reservee a l'administrateur. */
  adminWrites?: boolean;
  canCreate?: boolean;
  canEdit?: boolean;
  canDelete?: boolean;
  actions?: Action[];
  empty: string;
}

const list = (...values: string[]) => values.map((v) => ({ value: v, label: labels[v] ?? v }));

export const labels: Record<string, string> = {
  HUMIDITE_SOL: 'Humidité du sol', TEMPERATURE_SOL: 'Température du sol',
  HUMIDITE_AIR: "Humidité de l'air", TEMPERATURE_AIR: "Température de l'air",
  ACTIF: 'Actif', INACTIF: 'Inactif', EN_PANNE: 'En panne',
  LOW: 'Faible', MEDIUM: 'Moyen', HIGH: 'Élevé',
  PLANNED: 'Prévu', DONE: 'Fait', CANCELLED: 'Annulé', IN_PROGRESS: 'En cours', COMPLETED: 'Terminé',
  PENDING: 'En attente', ACCEPTED: 'Acceptée', REJECTED: 'Refusée',
  DRIP: 'Goutte à goutte', SPRINKLER: 'Aspersion', SURFACE: 'Gravitaire',
  ACTIVE: 'Actif', INACTIVE: 'Inactif', MAINTENANCE: 'Maintenance',
  UNREAD: 'Non lue', READ: 'Lue',
  WEATHER_ALERT: 'Météo', IRRIGATION_RECOMMENDATION: 'Irrigation', PEST_ALERT: 'Ravageurs', SENSOR_ALERT: 'Capteur',
  OPEN_METEO: 'Open-Meteo', SIMULATION: 'Simulation', MANUEL: 'Manuel', METEO: 'Météo', CAPTEUR: 'Capteur',
  true: 'Oui', false: 'Non',
};

const parcel: Field = {
  name: 'fieldId', label: 'Parcelle', type: 'select', required: true,
  from: { path: '/api/parcels', label: (r) => `${r['name']} (${r['cropType']})` },
};

export const resources: Resource[] = [
  {
    key: 'parcelles', service: 'Field Management', title: 'Parcelles', one: 'parcelle', path: '/api/parcels',
    columns: [{ name: 'name', label: 'Nom' }, { name: 'location', label: 'Lieu' }, { name: 'cropType', label: 'Culture' },
      { name: 'surfaceHectares', label: 'Surface (ha)' }, { name: 'ownerId', label: 'Propriétaire' }],
    fields: [
      { name: 'name', label: 'Nom', required: true },
      { name: 'location', label: 'Lieu', required: true },
      { name: 'latitude', label: 'Latitude', type: 'number', required: true, min: -90, max: 90 },
      { name: 'longitude', label: 'Longitude', type: 'number', required: true, min: -180, max: 180 },
      { name: 'surfaceHectares', label: 'Surface (ha)', type: 'number', required: true, min: 0.01 },
      { name: 'cropType', label: 'Culture', type: 'select', required: true,
        options: [{ value: 'TOMATE', label: 'Tomate' }, { value: 'BLE', label: 'Blé' }, { value: 'OLIVIER', label: 'Olivier' }] },
      { name: 'soilType', label: 'Type de sol', type: 'select', required: true,
        options: [{ value: 'ARGILEUX', label: 'Argileux' }, { value: 'SABLEUX', label: 'Sableux' }, { value: 'LIMONEUX', label: 'Limoneux' }] },
      { name: 'description', label: 'Description', type: 'textarea' }],
    actions: [
      { label: 'Actualiser la météo', method: 'POST', path: (r) => `/api/weather/fields/${r.id}/refresh`,
        done: 'Météo actualisée. Le risque et la recommandation arrivent dans quelques secondes.' },
      { label: "Conseil d'irrigation", method: 'POST', path: (r) => `/api/irrigation/recommendations/generate/${r.id}`,
        done: 'Recommandation calculée. Elle est dans la page Recommandations.' }],
    empty: 'Aucune parcelle. Ajoutez-en une : la météo, le risque et le conseil d’irrigation seront calculés tout seuls.',
  },
  {
    key: 'meteo', service: 'Weather', title: 'Relevés météo', one: 'relevé', path: '/api/weather', adminWrites: true,
    columns: [{ name: 'dateHeure', label: 'Date' }, { name: 'localisation', label: 'Lieu' }, { name: 'temperature', label: '°C' },
      { name: 'humidite', label: 'Humidité (%)' }, { name: 'vitesseVent', label: 'Vent (km/h)' }, { name: 'pluie', label: 'Pluie (mm)' },
      { name: 'source', label: 'Source' }],
    fields: [
      { name: 'localisation', label: 'Lieu', required: true },
      { name: 'temperature', label: 'Température (°C)', type: 'number', required: true, min: -50, max: 60 },
      { name: 'humidite', label: 'Humidité (%)', type: 'number', required: true, min: 0, max: 100 },
      { name: 'vitesseVent', label: 'Vent (km/h)', type: 'number', required: true, min: 0 },
      { name: 'pluie', label: 'Pluie (mm)', type: 'number', min: 0 },
      { name: 'description', label: 'Description', required: true }],
    empty: 'Aucun relevé. Ils arrivent dès qu’une parcelle est créée.',
  },
  {
    key: 'capteurs', service: 'Sensor & Telemetry', title: 'Capteurs', one: 'capteur', path: '/api/sensors',
    columns: [{ name: 'code', label: 'Code' }, { name: 'type', label: 'Type' }, { name: 'fieldId', label: 'Parcelle' },
      { name: 'status', label: 'État' }, { name: 'installedAt', label: 'Installé le' }],
    fields: [{ name: 'code', label: 'Code', required: true },
      { name: 'type', label: 'Type', type: 'select', required: true, options: list('HUMIDITE_SOL', 'TEMPERATURE_SOL', 'HUMIDITE_AIR', 'TEMPERATURE_AIR') },
      parcel, { name: 'status', label: 'État', type: 'select', options: list('ACTIF', 'INACTIF', 'EN_PANNE'), initial: 'ACTIF' },
      { name: 'installedAt', label: 'Installé le', type: 'date' }],
    empty: 'Aucun capteur. Un capteur actif envoie une mesure simulée toutes les 30 secondes.',
  },
  {
    key: 'risques', service: 'Pest Management', title: 'Risques ravageurs', one: 'risque', path: '/api/pests/risks',
    canCreate: false, canEdit: false, canDelete: false, fields: [],
    columns: [{ name: 'assessedAt', label: 'Date' }, { name: 'fieldName', label: 'Parcelle' }, { name: 'riskLevel', label: 'Risque' },
      { name: 'pestName', label: 'Ravageur' }, { name: 'recommendation', label: 'Conseil' }],
    empty: 'Aucune évaluation. Elle est calculée à chaque mise à jour de la météo.',
  },
  {
    key: 'observations', service: 'Pest Management', title: 'Observations', one: 'observation', path: '/api/pests/observations',
    columns: [{ name: 'observedAt', label: 'Date' }, { name: 'fieldId', label: 'Parcelle' }, { name: 'pestTypeId', label: 'Ravageur' },
      { name: 'severity', label: 'Gravité' }, { name: 'notes', label: 'Notes' }],
    fields: [parcel, { name: 'pestTypeId', label: 'Ravageur', type: 'select', required: true,
      from: { path: '/api/pests/types', label: (r) => String(r['name']), numeric: true } },
      { name: 'severity', label: 'Gravité', type: 'select', required: true, options: list('LOW', 'MEDIUM', 'HIGH') },
      { name: 'observedAt', label: 'Date', type: 'date' }, { name: 'notes', label: 'Notes', type: 'textarea' }],
    empty: 'Aucune observation.',
  },
  {
    key: 'traitements', service: 'Pest Management', title: 'Traitements', one: 'traitement', path: '/api/pests/treatments',
    columns: [{ name: 'sprayDate', label: 'Pulvérisation' }, { name: 'fieldId', label: 'Parcelle' }, { name: 'product', label: 'Produit' },
      { name: 'waitingHours', label: 'Délai (h)' }, { name: 'status', label: 'État' }],
    fields: [parcel, { name: 'product', label: 'Produit', required: true },
      { name: 'sprayDate', label: 'Pulvérisation', type: 'datetime-local', required: true },
      { name: 'waitingHours', label: 'Délai avant irrigation (h)', type: 'number', required: true, min: 0, max: 720 },
      { name: 'status', label: 'État', type: 'select', options: list('PLANNED', 'DONE', 'CANCELLED'), initial: 'PLANNED' }],
    empty: 'Aucun traitement.',
  },
  {
    key: 'ravageurs', service: 'Pest Management', title: 'Catalogue ravageurs', one: 'ravageur', path: '/api/pests/types', adminWrites: true,
    columns: [{ name: 'name', label: 'Nom' }, { name: 'minTemperature', label: 'Min °C' }, { name: 'maxTemperature', label: 'Max °C' },
      { name: 'minHumidity', label: 'Humidité min (%)' }, { name: 'recommendedTreatment', label: 'Traitement conseillé' }],
    fields: [{ name: 'name', label: 'Nom', required: true }, { name: 'minTemperature', label: 'Température min', type: 'number', required: true },
      { name: 'maxTemperature', label: 'Température max', type: 'number', required: true },
      { name: 'minHumidity', label: 'Humidité min (%)', type: 'number', required: true, min: 0, max: 100 },
      { name: 'recommendedTreatment', label: 'Traitement conseillé' }, { name: 'description', label: 'Description', type: 'textarea' }],
    empty: 'Aucun ravageur.',
  },
  {
    key: 'recommandations', service: 'Irrigation', title: 'Recommandations', one: 'recommandation', path: '/api/irrigation/recommendations',
    canCreate: false, canEdit: false, fields: [],
    columns: [{ name: 'recommendationDate', label: 'Date' }, { name: 'fieldName', label: 'Parcelle' }, { name: 'description', label: 'Conseil' },
      { name: 'priority', label: 'Priorité' }, { name: 'origin', label: 'Origine' }, { name: 'status', label: 'État' }],
    actions: [
      { label: 'Accepter', method: 'PATCH', path: (r) => `/api/irrigation/recommendations/${r.id}/status?status=ACCEPTED`,
        when: (r) => r['status'] === 'PENDING', done: 'Recommandation acceptée.' },
      { label: 'Refuser', method: 'PATCH', path: (r) => `/api/irrigation/recommendations/${r.id}/status?status=REJECTED`,
        when: (r) => r['status'] === 'PENDING', done: 'Recommandation refusée.' }],
    empty: 'Aucune recommandation. Créez une parcelle pour recevoir la première.',
  },
  {
    key: 'plans', service: 'Irrigation', title: "Plans d'irrigation", one: 'plan', path: '/api/irrigation/plans',
    columns: [{ name: 'startDate', label: 'Début' }, { name: 'endDate', label: 'Fin' }, { name: 'fieldId', label: 'Parcelle' },
      { name: 'waterQuantity', label: 'Eau (mm)' }, { name: 'status', label: 'État' }],
    fields: [parcel, { name: 'startDate', label: 'Début', type: 'datetime-local', required: true },
      { name: 'endDate', label: 'Fin', type: 'datetime-local', required: true },
      { name: 'waterQuantity', label: 'Eau (mm)', type: 'number', required: true, min: 0 },
      { name: 'recommendationId', label: 'Recommandation suivie', type: 'select',
        from: { path: '/api/irrigation/recommendations', label: (r) => `${r['fieldName']} : ${r['description']}`, numeric: true } },
      { name: 'status', label: 'État', type: 'select', options: list('PLANNED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'), initial: 'PLANNED' },
      { name: 'description', label: 'Description', type: 'textarea' }],
    empty: 'Aucun plan.',
  },
  {
    key: 'releves', service: 'Irrigation', title: 'Irrigations réalisées', one: 'irrigation', path: '/api/irrigation/records',
    columns: [{ name: 'irrigationDate', label: 'Date' }, { name: 'irrigationPlanId', label: 'Plan' }, { name: 'waterQuantity', label: 'Eau (mm)' },
      { name: 'duration', label: 'Durée (min)' }, { name: 'status', label: 'État' }],
    fields: [{ name: 'irrigationPlanId', label: 'Plan', type: 'select', required: true,
      from: { path: '/api/irrigation/plans', label: (r) => `Plan ${r.id} du ${String(r['startDate']).slice(0, 10)}`, numeric: true } },
      { name: 'irrigationDate', label: 'Date', type: 'datetime-local', required: true },
      { name: 'waterQuantity', label: 'Eau (mm)', type: 'number', required: true, min: 0 },
      { name: 'duration', label: 'Durée (min)', type: 'number', min: 0 },
      { name: 'status', label: 'État', type: 'select', options: list('COMPLETED', 'CANCELLED'), initial: 'COMPLETED' },
      { name: 'notes', label: 'Notes', type: 'textarea' }],
    empty: 'Aucune irrigation enregistrée.',
  },
  {
    key: 'systemes', service: 'Irrigation', title: "Systèmes d'irrigation", one: 'système', path: '/api/irrigation/systems',
    columns: [{ name: 'systemName', label: 'Nom' }, { name: 'fieldId', label: 'Parcelle' }, { name: 'irrigationMethod', label: 'Méthode' }, { name: 'status', label: 'État' }],
    fields: [{ name: 'systemName', label: 'Nom', required: true }, parcel,
      { name: 'irrigationMethod', label: 'Méthode', type: 'select', required: true, options: list('DRIP', 'SPRINKLER', 'SURFACE') },
      { name: 'capacity', label: 'Capacité (m³/h)', type: 'number', min: 0 },
      { name: 'efficiency', label: 'Efficacité (0 à 1)', type: 'number', min: 0, max: 1 },
      { name: 'installationDate', label: 'Installé le', type: 'date' },
      { name: 'status', label: 'État', type: 'select', options: list('ACTIVE', 'INACTIVE', 'MAINTENANCE'), initial: 'ACTIVE' }],
    empty: 'Aucun système.',
  },
  {
    key: 'regles', service: 'Irrigation', title: 'Règles', one: 'règle', path: '/api/irrigation/rules', adminWrites: true,
    columns: [{ name: 'name', label: 'Nom' }, { name: 'soilMoistureThreshold', label: 'Sol sec sous (%)' },
      { name: 'temperatureThreshold', label: 'Chaleur dès (°C)' }, { name: 'active', label: 'Active' }],
    fields: [{ name: 'name', label: 'Nom', required: true }, { name: 'description', label: 'Description', type: 'textarea' },
      { name: 'soilMoistureThreshold', label: 'Seuil humidité du sol (%)', type: 'number', required: true, min: 0, max: 100 },
      { name: 'temperatureThreshold', label: 'Seuil température (°C)', type: 'number' },
      { name: 'humidityThreshold', label: "Seuil humidité de l'air (%)", type: 'number', min: 0, max: 100 },
      { name: 'active', label: 'Active', type: 'checkbox', initial: true }],
    empty: 'Aucune règle.',
  },
  {
    key: 'besoins', service: 'Irrigation', title: 'Besoins en eau', one: 'besoin', path: '/api/irrigation/crop-requirements', adminWrites: true,
    columns: [{ name: 'cropType', label: 'Culture' }, { name: 'growthStage', label: 'Stade' }, { name: 'waterRequirementPerDay', label: 'Eau (mm/jour)' }, { name: 'optimalTemperature', label: 'Optimum (°C)' }],
    fields: [{ name: 'cropType', label: 'Culture', required: true }, { name: 'growthStage', label: 'Stade' },
      { name: 'waterRequirementPerDay', label: 'Eau (mm/jour)', type: 'number', required: true, min: 0.1 },
      { name: 'optimalTemperature', label: 'Température optimale', type: 'number' },
      { name: 'optimalHumidity', label: 'Humidité optimale (%)', type: 'number', min: 0, max: 100 }],
    empty: 'Aucun besoin en eau.',
  },
  {
    key: 'notifications', service: 'Notification', title: 'Notifications', one: 'notification', path: '/api/notifications', adminWrites: true,
    columns: [{ name: 'createdAt', label: 'Date' }, { name: 'type', label: 'Type' }, { name: 'title', label: 'Titre' }, { name: 'message', label: 'Message' }, { name: 'status', label: 'État' }],
    fields: [{ name: 'userId', label: 'Utilisateur', required: true }, { name: 'title', label: 'Titre', required: true },
      { name: 'message', label: 'Message', type: 'textarea', required: true },
      { name: 'type', label: 'Type', type: 'select', required: true, options: list('WEATHER_ALERT', 'IRRIGATION_RECOMMENDATION', 'PEST_ALERT', 'SENSOR_ALERT') }],
    actions: [{ label: 'Marquer comme lue', method: 'PATCH', path: (r) => `/api/notifications/${r.id}/read`, when: (r) => r['status'] === 'UNREAD', done: 'Notification lue.' }],
    canDelete: true, empty: 'Aucune notification.',
  },
  {
    key: 'utilisateurs', service: 'User', title: 'Utilisateurs', one: 'utilisateur', path: '/api/users', adminWrites: true,
    columns: [{ name: 'username', label: 'Identifiant' }, { name: 'fullName', label: 'Nom' }, { name: 'email', label: 'E-mail' }, { name: 'region', label: 'Région' }, { name: 'active', label: 'Actif' }],
    fields: [{ name: 'username', label: 'Identifiant (celui de Keycloak)', required: true }, { name: 'fullName', label: 'Nom complet', required: true },
      { name: 'email', label: 'E-mail', type: 'email', required: true }, { name: 'phone', label: 'Téléphone' }, { name: 'region', label: 'Région' },
      { name: 'active', label: 'Actif', type: 'checkbox', initial: true }],
    empty: 'Aucun profil.',
  },
];
