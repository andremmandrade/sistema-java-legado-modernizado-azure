
package dao;


import control.Funcionario;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.FuncionarioWrite;
import view.FuncionarioView;

public class FuncionarioDAO {
        private static final Logger logger = Logger.getLogger(FuncionarioDAO.class.getName());

        public static void cadastrar(Funcionario c) {
                // ...existing code...
        }

        public static void insere(
                String nome,
                String cpf,
                String email,
                String fone,
                String idade,
                String salario,
                String fonec,
                String numero,
                String data,
                String departamento,
                String funcao,
                String observacao,
                String sexo
        ) {
                String sql = "INSERT INTO funcionarios (Nome,CPF,Email,Fixo,Idade,Salario,Celular,Numero,Data1,Departamento,Funcao,Observacao,Sexo) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
                Conexao con = new Conexao();
                try (Connection conn = con.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
                        stmt.setString(1, nome);
                        stmt.setString(2, cpf);
                        stmt.setString(3, email);
                        stmt.setString(4, fone);
                        stmt.setString(5, idade);
                        stmt.setString(6, salario);
                        stmt.setString(7, fonec);
                        stmt.setString(8, numero);
                        stmt.setString(9, data);
                        stmt.setString(10, departamento);
                        stmt.setString(11, funcao);
                        stmt.setString(12, observacao);
                        stmt.setString(13, sexo);
                        int res = stmt.executeUpdate();
                        if (res >= 1) {
                                logger.info("Inserção realizada!");
                        } else {
                                logger.warning("Inserção NÃO realizada!");
                        }
                } catch (SQLException e) {
                        logger.log(Level.SEVERE, "Erro ao inserir funcionário", e);
                }
        }
 
        public static ArrayList<Funcionario> funcionario() {
                String sql = "SELECT * FROM funcionarios";
                FuncionarioWrite.cadastros = new ArrayList<>();
                try {
                        Conexao con = new Conexao();
                        try (Connection conn = con.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
                                ResultSet consulta = stmt.executeQuery();
                                while (consulta.next()) {
                                        Funcionario p = new Funcionario();
                                        p.nome = consulta.getString("Nome");
                                        p.cpf = consulta.getString("CPF");
                                        p.email = consulta.getString("Email");
                                        p.fone = consulta.getString("Fixo");
                                        p.idade = consulta.getString("Idade");
                                        p.salario = consulta.getString("Salario");
                                        p.fonec = consulta.getString("Celular");
                                        p.numero = consulta.getString("Numero");
                                        p.data = consulta.getString("Data1");
                                        p.departamento = consulta.getString("Departamento");
                                        p.funcao = consulta.getString("Funcao");
                                        p.observacao = consulta.getString("Observacao");
                                        p.sexo = consulta.getString("Sexo");
                                        p.id = consulta.getString("id");
                                        FuncionarioWrite.cadastros.add(p);
                                }
                        }
                } catch (SQLException e) {
                        logger.log(Level.SEVERE, "Erro ao buscar funcionários", e);
                }
                return FuncionarioWrite.cadastros;
        }

        public static void atualiza(
                String nome,
                String cpf,
                String email,
                String fone,
                String idade,
                String salario,
                String fonec,
                String numero,
                String data,
                String departamento,
                String funcao,
                String observacao,
                String sexo
        ) {
                String sql = "UPDATE funcionarios SET Nome = ?, CPF = ?, Email = ?, Fixo = ?, Idade = ?, Salario = ?, Celular = ?, Numero = ?, Data1 = ?, Departamento = ?, Funcao = ?, Observacao = ?, Sexo = ? WHERE CPF = ?";
                Conexao con = new Conexao();
                try (Connection conn = con.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
                        stmt.setString(1, nome);
                        stmt.setString(2, cpf);
                        stmt.setString(3, email);
                        stmt.setString(4, fone);
                        stmt.setString(5, idade);
                        stmt.setString(6, salario);
                        stmt.setString(7, fonec);
                        stmt.setString(8, numero);
                        stmt.setString(9, data);
                        stmt.setString(10, departamento);
                        stmt.setString(11, funcao);
                        stmt.setString(12, observacao);
                        stmt.setString(13, sexo);
                        stmt.setString(14, Funcionario.id);

                        int res = stmt.executeUpdate();
                        if (res >= 1) {
                                logger.info("Atualização realizada!");
                        } else {
                                logger.warning("Atualização NÃO realizada!");
                        }
                } catch (SQLException e) {
                        logger.log(Level.SEVERE, "Erro ao atualizar funcionário", e);
                }
        }

        public static void cleartable() {
                String sql = "DELETE FROM funcionarios";
                Conexao con = new Conexao();
                try (Connection conn = con.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
                        int res = stmt.executeUpdate();
                        if (res >= 1) {
                                logger.info("Exclusão em massa realizada!");
                        } else {
                                logger.warning("Exclusão em massa não alterou registros.");
                        }
                } catch (SQLException e) {
                        logger.log(Level.SEVERE, "Erro ao limpar tabela de funcionários", e);
                }
        }

        public static void clearRow() {
                Funcionario.id = FuncionarioWrite.cadastros.get(FuncionarioView.index).cpf;
                String sql = "DELETE FROM funcionarios WHERE CPF = ?";
                Conexao con = new Conexao();
                try (Connection conn = con.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
                        stmt.setString(1, Funcionario.id);
                        int res = stmt.executeUpdate();
                        if (res >= 1) {
                                logger.info("Exclusão de registro realizada!");
                        } else {
                                logger.warning("Exclusão de registro não alterou registros.");
                        }
                } catch (SQLException e) {
                        logger.log(Level.SEVERE, "Erro ao excluir funcionário", e);
                }
        }
}