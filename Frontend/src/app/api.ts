import { auth } from './auth';
import { settings } from './settings';

export type Row = Record<string, unknown> & { id?: string | number };

export class ApiError extends Error {
  constructor(message: string, readonly status: number, readonly fields: Record<string, string> = {}) {
    super(message);
  }
}

const DEFAULT_MESSAGES: Record<number, string> = {
  401: 'Votre session a expiré. Reconnectez-vous.',
  403: "Vous n'avez pas le droit d'effectuer cette action.",
  404: 'Élément introuvable.',
  503: 'Ce service est temporairement indisponible. Réessayez dans un instant.',
};

/** Appel HTTP vers la Gateway avec le JWT de l'utilisateur ; les erreurs Problem Details deviennent des ApiError. */
export async function api<T>(method: string, path: string, body?: unknown): Promise<T> {
  const headers: Record<string, string> = { Authorization: 'Bearer ' + (await auth.token()) };
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  let response: Response;
  try {
    response = await fetch(settings.gateway + path, {
      method, headers, body: body === undefined ? undefined : JSON.stringify(body),
    });
  } catch {
    throw new ApiError('Le serveur est injoignable. Vérifiez que la Gateway est démarrée.', 0);
  }
  const text = await response.text();
  let data: any = null;
  try {
    data = text ? JSON.parse(text) : null;
  } catch {
    data = null;
  }
  if (!response.ok) {
    throw new ApiError(data?.detail ?? data?.message ?? DEFAULT_MESSAGES[response.status]
      ?? `Erreur ${response.status}.`, response.status, data?.errors ?? data?.erreurs ?? {});
  }
  return data as T;
}
