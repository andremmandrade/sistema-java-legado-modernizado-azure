import { useEffect, useState } from 'react';
import EntityTable from '../components/EntityTable';
import { fetchProdutos } from '../api/catalog';

export default function ProdutosPage() {
  const [rows, setRows] = useState([]);

  useEffect(() => {
    fetchProdutos().then(setRows);
  }, []);

  return (
    <section>
      <h1>Produtos</h1>
      <EntityTable
        columns={[
          { key: 'id', label: 'ID' },
          { key: 'nome', label: 'Nome' },
          { key: 'categoria', label: 'Categoria' },
          { key: 'quantidade', label: 'Quantidade' }
        ]}
        rows={rows}
      />
    </section>
  );
}
