
package dao;


import control.Fornecedor;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.FornecedorWrite;
import view.FornecedorView;

public class FornecedorDAO {
    private static final Logger logger = Logger.getLogger(FornecedorDAO.class.getName());

    public static void cadastrar(Fornecedor c) {
        // ...existing code...
    }

    public static void insere(
        String nome,
        String cnpj,
        String email,
        String fone,
        String numero,
        String descricao,
        String fonec,
        String cep,
        String bairro,
        String estado,
        String cidade,
        String rua
    ) {
        String sql = "INSERT INTO fornecedores (Nome,CNPJ,Email,Fixo,Numero,Descricao,Celular,CEP,Bairro,Estado,Cidade,Rua) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
        Conexao con = new Conexao();
        try (Connection conn = con.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nome);
            stmt.setString(2, cnpj);
            stmt.setString(3, email);
            stmt.setString(4, fone);
            stmt.setString(5, numero);
            stmt.setString(6, descricao);
            stmt.setString(7, fonec);
            stmt.setString(8, cep);
            stmt.setString(9, bairro);
            stmt.setString(10, estado);
            stmt.setString(11, cidade);
            stmt.setString(12, rua);
            int res = stmt.executeUpdate();
            if (res >= 1) {
                logger.info("Inserção realizada!");
            } else {
                logger.warning("Inserção NÃO realizada!");
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erro ao inserir fornecedor", e);
        }
    }
 
    public static ArrayList<Fornecedor> fornecedor() {
        String sql = "SELECT * FROM fornecedores";
        FornecedorWrite.produtos = new ArrayList<>();
        try {
            Conexao con = new Conexao();
            try (Connection conn = con.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
                ResultSet consulta = stmt.executeQuery();
                while (consulta.next()) {
                    Fornecedor p = new Fornecedor();
                    p.nome = consulta.getString("Nome");
                    p.cnpj = consulta.getString("CNPJ");
                    p.email = consulta.getString("Email");
                    p.fone = consulta.getString("Fixo");
                    p.numero = consulta.getString("Numero");
                    p.descricao = consulta.getString("Descricao");
                    p.fonec = consulta.getString("Celular");
                    p.cep = consulta.getString("CEP");
                    p.bairro = consulta.getString("Bairro");
                    p.estado = consulta.getString("Estado");
                    p.cidade = consulta.getString("Cidade");
                    p.rua = consulta.getString("Rua");
                    p.id = consulta.getString("id");
                    FornecedorWrite.produtos.add(p);
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erro ao buscar fornecedores", e);
        }
        return FornecedorWrite.produtos;
    }
        
                public static void atualiza(
                            String nome,
                            String cnpj,
                            String email,
                            String fone,
                            String numero,
                            String descricao,
                            String fonec,
                            String cep,
                            String bairro,
                            String estado,
                            String cidade,
                            String rua  
        ){
        
            String sql = "UPDATE fornecedores SET Nome = '"+nome+"',CNPJ = '"+cnpj+"',Email = '"+email+"',Fixo = '"+fone+"',Numero = '"+numero+"',Descricao = '"+descricao+"',Celular = '"+fonec+"',CEP = '"+cep+"',Bairro = '"+bairro+"',Estado = '"+estado+"',Cidade = '"+cidade+"',Rua = '"+rua+"' WHERE CNPJ = '"+Fornecedor.id+"' ;";
            
		Conexao con = new Conexao();
                
		int res = con.executeUpdate(sql);
		if (res >= 1) {
			System.out.println("Inserção realizada!");
		} else {
			System.err.println("Inserção NÃO realizada!");
		}
        
        }
                
                
                public static void cleartable(){
              String sql = "delete from fornecedores";

		Conexao con = new Conexao();
                
		int res = con.executeUpdate(sql);
		if (res >= 1) {
			System.out.println("Inserção realizada!");
		} else {
			System.err.println("Inserção NÃO realizada!");
		}
        }
                
            public static void clearRow(){
              Fornecedor.id = FornecedorWrite.produtos.get(FornecedorView.index).cnpj;
              String sql = "delete from fornecedores WHERE CNPJ = '"+Fornecedor.id+"' ;";

		Conexao con = new Conexao();
                
		int res = con.executeUpdate(sql);
		if (res >= 1) {
			System.out.println("Inserção realizada!");
		} else {
			System.err.println("Inserção NÃO realizada!");
		}
        }        
}
