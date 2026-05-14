import { useEffect, useState } from 'react';
import EntityTable from '../components/EntityTable';
import { fetchFuncionarios } from '../api/catalog';

export default function FuncionariosPage() {
  const [rows, setRows] = useState([]);

  useEffect(() => {
    fetchFuncionarios().then(setRows);
  }, []);

  return (
    <section>
      <h1>Funcionarios</h1>
      <EntityTable
        columns={[
          { key: 'id', label: 'ID' },
          { key: 'nome', label: 'Nome' },
          { key: 'departamento', label: 'Departamento' },
          { key: 'funcao', label: 'Funcao' }
        ]}
        rows={rows}
      />
    </section>
  );
}
