import { useState } from 'react';
import { Navigate, useNavigate } from 'react-router';
import { useAuth } from '../hooks/useAuth.js';

function LoginPage() {
  const [nombreUsuario, setNombreUsuario] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [enviando, setEnviando] = useState(false);
  const { login, isAuthenticated } = useAuth();
  const navigate = useNavigate();

  if (isAuthenticated) {
    return <Navigate to="/" replace />;
  }

  const handleSubmit = async (event) => {
    event.preventDefault();
    setError('');
    setEnviando(true);

    try {
      await login(nombreUsuario.trim(), password);
      navigate('/', { replace: true });
    } catch (requestError) {
      setError(requestError.message || 'No fue posible iniciar sesión.');
    } finally {
      setEnviando(false);
    }
  };

  return (
    <main className="login-screen">
      <section className="login-aside">
        <div className="login-brand">
          <div className="brand-symbol brand-symbol-large">SC</div>
          <div>
            <strong>Salita</strong>
            <span>Gestión comunitaria</span>
          </div>
        </div>
        <div className="login-message">
          <p className="eyebrow eyebrow-light">COOPERATIVA DE TRABAJADORES INFORMÁTICOS</p>
          <h1>Organizar el territorio. <span>Construir comunidad.</span></h1>
          <p>Plataforma de gestión para visitas, hogares y relevamientos territoriales.</p>
        </div>
        <div className="login-aside-footer">SISTEMA DE GESTIÓN TERRITORIAL · SALITA</div>
      </section>

      <section className="login-main">
        <form className="login-card" onSubmit={handleSubmit}>
          <p className="eyebrow">ACCESO AL SISTEMA</p>
          <h2>Iniciar sesión</h2>
          <p className="muted-text">Ingresá con el usuario que te asignaron.</p>

          {error && <div className="form-alert" role="alert">{error}</div>}

          <label className="form-field">
            <span>Nombre de usuario</span>
            <input
              autoComplete="username"
              value={nombreUsuario}
              onChange={(event) => setNombreUsuario(event.target.value)}
              placeholder="Tu usuario"
              required
            />
          </label>

          <label className="form-field">
            <span>Contraseña</span>
            <input
              type="password"
              autoComplete="current-password"
              value={password}
              onChange={(event) => setPassword(event.target.value)}
              placeholder="Tu contraseña"
              required
            />
          </label>

          <button className="button button-primary button-wide" type="submit" disabled={enviando}>
            {enviando ? 'Ingresando…' : 'Ingresar al sistema'}
            <span className="material-symbols-outlined" aria-hidden="true">arrow_forward</span>
          </button>
          <p className="login-footnote">El acceso y los permisos son verificados por el backend.</p>
        </form>
      </section>
    </main>
  );
}

export default LoginPage;
