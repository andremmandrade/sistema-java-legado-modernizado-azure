# Technical Findings - Deep Assessment

## 1. Architecture and coupling

### Findings
- UI, business, and persistence concerns are mixed across Swing views and static control classes.
- Domain state is stored in mutable static arrays and static lists.
- DAO layer is static and called directly from UI flows.

### Evidence
- src/view/ClienteView.java (large UI class with action handlers and workflow logic)
- src/control/Cliente.java: global mutable static fields (v[], id)
- src/model/ClienteWrite.java: static in-memory lists
- src/dao/ClienteDAO.java: static persistence methods called without service abstraction

### Impact
- Hard to test, hard to scale, hard to split by service boundary.

## 2. Security findings

### Findings
- SQL injection risk across all core DAOs.
- Credentials loaded from local files and copied to mutable static connection fields.
- Query strings can expose sensitive values in logs.

### Evidence
- src/dao/ClienteDAO.java: INSERT/UPDATE/DELETE with concatenated input values
- src/dao/FornecedorDAO.java: concatenated SQL patterns
- src/dao/FuncionarioDAO.java: concatenated SQL patterns
- src/dao/ProdutoDAO.java: concatenated SQL and user-driven search field concatenation
- src/control/ReadFiles.java: reads ip.txt, usr.txt, pass.txt
- src/dao/Conexao.java: static url/usr/pass and System.out.println(query)

### Impact
- High exploitability and compliance risk.

## 3. Reliability and scalability findings

### Findings
- No connection pool.
- executeQuery returns ResultSet tied to open connection with close commented out.
- Broad catch blocks suppress errors without recovery strategy.

### Evidence
- src/dao/Conexao.java: executeQuery with commented con.close()
- src/dao/ClienteDAO.java and src/dao/ProdutoDAO.java: empty catch(SQLException e) blocks

### Impact
- Connection leaks, unpredictable runtime failures, weak observability.

## 4. Delivery and operability findings

### Findings
- Build uses NetBeans + Ant project model.
- Java target configured at 1.8.
- No tests in repository.
- Logging and error handling are UI/dialog based.

### Evidence
- nbproject/project.properties: javac.source=1.8 and javac.target=1.8
- build.xml: NetBeans-generated Ant build wrapper
- src/**/*Test*.java: no files found
- src/dao/Conexao.java: JOptionPane and System.out based operational feedback

### Impact
- Limited automation, high release risk, no cloud-native operability baseline.

## 5. Code quality and maintainability findings

### Findings
- Very large UI classes, duplicated CRUD logic across modules, duplicated table models.
- Global mutable state and static methods violate SOLID boundaries.

### Evidence
- src/view/ProdutosView.java: 1104 LOC
- src/view/ClienteView.java: 922 LOC
- src/tablemodel/*.java: repeated patterns for each domain
- src/control/Valida.java: static global flag and cross-module in-memory validations

### Impact
- High maintenance cost and high regression risk.

## 6. Integration and environment findings

### Findings
- Local file-based configuration and machine-specific path references.
- Direct network interface probing logic mixed into control layer.

### Evidence
- src/view/conexao.java: hardcoded path C:\\Users\\Rogi\\AppData\\Roaming\\postgresql\\
- src/control/GetIp.java: host and interface enumeration logic in app code

### Impact
- Environment portability and repeatability issues.
