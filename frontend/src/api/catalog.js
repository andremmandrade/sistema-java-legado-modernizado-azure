import { getJson } from './http';

const mocks = {
  clientes: [
    { id: '1', nome: 'Ana Silva', email: 'ana@empresa.com', cidade: 'Brasilia' },
    { id: '2', nome: 'Carlos Rocha', email: 'carlos@empresa.com', cidade: 'Goiania' }
  ],
  fornecedores: [
    { id: '1', nome: 'Fornecedor Norte', cnpj: '12.345.678/0001-90', cidade: 'Brasilia' }
  ],
  funcionarios: [
    { id: '1', nome: 'Mariana Lima', departamento: 'Comercial', funcao: 'Vendedora' }
  ],
  produtos: [
    { id: '1', nome: 'Notebook X', categoria: 'Informatica', quantidade: '12' }
  ]
};

async function withMockFallback(path, mockKey) {
  try {
    return await getJson(path);
  } catch {
    return mocks[mockKey];
  }
}

export const fetchClientes = () => withMockFallback('/clientes', 'clientes');
export const fetchFornecedores = () => withMockFallback('/fornecedores', 'fornecedores');
export const fetchFuncionarios = () => withMockFallback('/funcionarios', 'funcionarios');
export const fetchProdutos = () => withMockFallback('/produtos', 'produtos');
