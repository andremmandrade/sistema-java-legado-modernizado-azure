import { useEffect, useState } from 'react';
import EntityTable from '../components/EntityTable';
import { fetchClientes } from '../api/catalog';

export default function ClientesPage() {
  const [rows, setRows] = useState([]);

  useEffect(() => {
    fetchClientes().then(setRows);
  }, []);

  return (
    <section>
      <h1>Clientes</h1>
      <EntityTable
        columns={[
          { key: 'id', label: 'ID' },
          { key: 'nome', label: 'Nome' },
          { key: 'email', label: 'Email' },
          { key: 'cidade', label: 'Cidade' }
        ]}
        rows={rows}
      />
    </section>
  );
}
