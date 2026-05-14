import { API_BASE_URL } from '../api/http';

export default function ConexaoPage() {
  return (
    <section>
      <h1>Conexao com Backend</h1>
      <div className="connection-box">
        <p>Base URL configurada:</p>
        <code>{API_BASE_URL}</code>
      </div>
      <p className="hint">
        Defina o arquivo .env com VITE_API_BASE_URL para apontar ao backend/BFF.
      </p>
    </section>
  );
}
