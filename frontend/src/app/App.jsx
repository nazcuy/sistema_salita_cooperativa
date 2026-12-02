import { BrowserRouter } from 'react-router';
import { AuthProvider } from '../features/auth/context/AuthContext.jsx';
import AppRouter from './router/AppRouter.jsx';

function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <AppRouter />
      </AuthProvider>
    </BrowserRouter>
  );
}

export default App;
