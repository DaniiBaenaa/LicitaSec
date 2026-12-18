import api, { setToken } from './api';

// Iniciar sesión con las credenciales del usuario
export async function login(email, password) {
  const response = await api.post('/auth/login', {
    email,
    password,
  });

  const { token, email: correo, rol, id } = response.data;

  if (!token || !correo || !rol || id == null) {
    throw new Error('Respuesta de autenticación incorrecta');
  }

  setToken(token);

  return {
    id,
    email: correo,
    rol,
  };
}

// Cerrar la sesión del usuario
export async function logout() {
  try {
    await api.post('/auth/logout');
  } finally {
    setToken(null);
  }
}

// Gestionar los errores de autenticación y permisos
export function getMensajeError(error) {
  const estado = error.response?.status;

  switch (estado) {
    case 400:
      return 'Los datos introducidos no son válidos.';
    case 401:
      return 'Credenciales incorrectas o sesión caducada.';
    case 403:
      return 'No tienes permisos para realizar esta acción.';
    default:
      return 'No se ha podido completar la operación.';
  }
}