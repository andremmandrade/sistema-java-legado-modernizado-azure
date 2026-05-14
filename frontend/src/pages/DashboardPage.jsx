import { Link } from 'react-router-dom';

const cards = [
  { title: 'Clientes', to: '/clientes', text: 'Consulta e cadastro em API dedicada.' },
  { title: 'Fornecedores', to: '/fornecedores', text: 'Migracao do modulo de parceiros.' },
  { title: 'Funcionarios', to: '/funcionarios', text: 'RH e operacao em fronteira desacoplada.' },
  { title: 'Produtos', to: '/produtos', text: 'Catalogo pronto para BFF e observabilidade.' }
];

export default function DashboardPage() {
  return (
    <section>
      <header className="hero">
        <h1>UI segregada do legado Swing</h1>
        <p>
          Esta interface React roda separada do monolito e se conecta por contratos HTTP.
          O objetivo e habilitar migracao incremental com zero parada.
        </p>
      </header>

      <div className="card-grid">
        {cards.map((card) => (
          <Link to={card.to} key={card.title} className="card-link">
            <article className="card">
              <h2>{card.title}</h2>
              <p>{card.text}</p>
            </article>
          </Link>
        ))}
      </div>
    </section>
  );
}
