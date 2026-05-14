import { Link, NavLink } from 'react-router-dom';

const items = [
  { to: '/', label: 'Visao Geral' },
  { to: '/clientes', label: 'Clientes' },
  { to: '/fornecedores', label: 'Fornecedores' },
  { to: '/funcionarios', label: 'Funcionarios' },
  { to: '/produtos', label: 'Produtos' },
  { to: '/conexao', label: 'Conexao' }
];

export default function Layout({ children }) {
  return (
    <div className="app-shell">
      <aside className="nav-shell">
        <Link to="/" className="brand">SISTEMA-JAVA UI</Link>
        <p className="brand-sub">Swing -> React</p>
        <nav>
          {items.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
            >
              {item.label}
            </NavLink>
          ))}
        </nav>
      </aside>
      <main className="content-shell">{children}</main>
    </div>
  );
}
