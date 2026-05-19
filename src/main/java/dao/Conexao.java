
package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Conexao {
    private static final Logger LOGGER = Logger.getLogger(Conexao.class.getName());
    public static String url = "";
    public static String usr = "";
    public static String pass = "";
    private static boolean loaded;
    
    public Conexao() {
        loadConfiguration();
    }

    private static synchronized void loadConfiguration() {
        if (loaded) {
            return;
        }

        control.ReadFiles.ler();
        String envUrl = System.getenv("DB_URL");
        String envUser = System.getenv("DB_USER");
        String envPass = System.getenv("DB_PASS");

        if (envUrl != null && !envUrl.trim().isEmpty()) {
            url = envUrl.trim();
        }
        if (envUser != null && !envUser.trim().isEmpty()) {
            usr = envUser.trim();
        }
        if (envPass != null) {
            pass = envPass;
        }

        loaded = true;
    }
    
    public static Connection getConnection() {
        loadConfiguration();
        try {
            Class.forName("org.postgresql.Driver");

            return DriverManager.getConnection(url, usr, pass);
        } catch (ClassNotFoundException ex) {
            JOptionPane.showMessageDialog(null, "O driver não foi encontrado", "Erro", JOptionPane.ERROR_MESSAGE);
            LOGGER.log(Level.SEVERE, "Driver PostgreSQL nao encontrado", ex);
            return null;
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Problemas com a conexão\n" + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            LOGGER.log(Level.SEVERE, "Falha ao obter conexao com banco", ex);
            return null;
        }
    }
 
    public int executeUpdate(String query) {
        try (Connection con = getConnection(); Statement stm = con.createStatement()) {
            return stm.executeUpdate(query);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Problemas com a conexão\n" + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            LOGGER.log(Level.SEVERE, "Falha ao executar update", ex);
            return 0;
        }
    }

    public int executeUpdate(String query, Object... params) {
        try (Connection con = getConnection(); PreparedStatement stm = con.prepareStatement(query)) {
            for (int i = 0; i < params.length; i++) {
                stm.setObject(i + 1, params[i]);
            }
            return stm.executeUpdate();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Problemas com a conexão\n" + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            LOGGER.log(Level.SEVERE, "Falha ao executar update parametrizado", ex);
            return 0;
        }
    }
 
    public ResultSet executeQuery(String query) {
        try {
            Connection con = getConnection();
            Statement stm = con.createStatement();
            return stm.executeQuery(query);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Problemas com a conexão\n" + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            LOGGER.log(Level.SEVERE, "Falha ao executar query", ex);
            return null;
        }
    }
}
