import { useState } from 'react';
import { login, getMensajeError } from '../services/authService';

function Login({ onLogin }) {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [cargando, setCargando] = useState(false);

  // Procesar el formulario de inicio de sesión
  async function iniciarSesion(event) {
    event.preventDefault();
    setError('');
    setCargando(true);

    try {
      const usuario = await login(email.trim(), password);
      onLogin(usuario);
    } catch (error) {
      setError(getMensajeError(error));
    } finally {
      setCargando(false);
    }
  }

  return (
    <section className="login-card">
      <h2>Iniciar sesión</h2>

      <p className="subtitle">
        Introduce tus credenciales para acceder al portal.
      </p>

      <form onSubmit={iniciarSesion}>
        <div className="form-group">
          <label htmlFor="email">Correo electrónico</label>
          <input
            id="email"
            type="email"
            value={email}
            onChange={(event) => setEmail(event.target.value)}
            placeholder="usuario@licitasec.local"
            autoComplete="username"
            required
          />
        </div>

        <div className="form-group">
          <label htmlFor="password">Contraseña</label>
          <input
            id="password"
            type="password"
            value={password}
            onChange={(event) => setPassword(event.target.value)}
            placeholder="Introduce tu contraseña"
            autoComplete="current-password"
            required
          />
        </div>

        {error && (
          <div className="error" role="alert">
            {error}
          </div>
        )}

        <button
          className="login-button"
          type="submit"
          disabled={cargando}
        >
          {cargando ? 'Iniciando sesión...' : 'Iniciar sesión'}
        </button>
      </form>
    </section>
  );
}

export default Login;