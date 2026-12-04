export async function request(url: string, errorMessage: string, options?: RequestInit): Promise<Response> {
  const response = await fetch(url, options);

  if (!response.ok) {
    throw new Error(`${errorMessage}. Код HTTP: ${response.status}.`);
  }

  return response;
}

export async function requestJson<T>(url: string, errorMessage: string, options?: RequestInit): Promise<T> {
  const response = await request(url, errorMessage, options);
  return response.json();
}
