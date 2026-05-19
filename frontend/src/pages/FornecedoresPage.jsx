import { useEffect, useState } from 'react';
import EntityTable from '../components/EntityTable';
import { fetchFornecedores } from '../api/catalog';

export default function FornecedoresPage() {
  const [rows, setRows] = useState([]);

  useEffect(() => {
    fetchFornecedores().then(setRows);
  }, []);

  return (
    <section>
      <h1>Fornecedores</h1>
      <EntityTable
        columns={[
          { key: 'id', label: 'ID' },
          { key: 'nome', label: 'Nome' },
          { key: 'cnpj', label: 'CNPJ' },
          { key: 'cidade', label: 'Cidade' }
        ]}
        rows={rows}
      />
    </section>
  );
}
