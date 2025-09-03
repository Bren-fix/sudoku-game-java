import java.util.*;

/**
 * Sudoku no terminal (POO) — compatível com os argumentos da DIO:
 * Cada argumento tem o formato: x,y;valor,isFixed
 * Ex.: 0,0;4,false
 *
 * Comandos no jogo:
 *  - set x y v    -> coloca valor v (1..9) na posição (x,y)
 *  - clear x y    -> limpa a posição (x,y) se não for fixa
 *  - show         -> mostra o tabuleiro
 *  - check        -> valida linhas, colunas e subgrades
 *  - help         -> mostra os comandos
 *  - exit         -> sai do jogo
 *
 * Coordenadas são 0-based (x=coluna 0..8, y=linha 0..8).
 */
public class sudokuGame {

    // --------- MODELO ---------
    static class Cell {
        private int value;      // 0 == vazio
        private final boolean fixed;

        public Cell(int value, boolean fixed) {
            this.value = value;
            this.fixed = fixed;
        }

        public int getValue() { return value; }
        public boolean isFixed() { return fixed; }
        public void setValue(int v) { this.value = v; }
        public void clear() { this.value = 0; }
    }

    static class Board {
        private final Cell[][] grid = new Cell[9][9];

        public Board() {
            // inicia vazio
            for (int y = 0; y < 9; y++) {
                for (int x = 0; x < 9; x++) {
                    grid[y][x] = new Cell(0, false);
                }
            }
        }

        public void setInitial(int x, int y, int value, boolean fixed) {
            checkBounds(x, y);
            if (value < 0 || value > 9) throw new IllegalArgumentException("Valor inválido: " + value);
            grid[y][x] = new Cell(value, fixed);
        }

        public boolean setValue(int x, int y, int value) {
            checkBounds(x, y);
            if (grid[y][x].isFixed()) {
                System.out.println("Posição (" + x + "," + y + ") é fixa e não pode ser alterada.");
                return false;
            }
            if (value < 1 || value > 9) {
                System.out.println("Valor deve ser entre 1 e 9.");
                return false;
            }
            if (!isValidPlacement(x, y, value)) {
                System.out.println("Movimento inválido: conflita com regra de linha/coluna/subgrade.");
                return false;
            }
            grid[y][x].setValue(value);
            return true;
        }

        public boolean clear(int x, int y) {
            checkBounds(x, y);
            if (grid[y][x].isFixed()) {
                System.out.println("Posição (" + x + "," + y + ") é fixa e não pode ser limpa.");
                return false;
            }
            grid[y][x].clear();
            return true;
        }

        public boolean isValidPlacement(int x, int y, int value) {
            checkBounds(x, y);
            // Temporariamente limpa a célula atual para validar (quando trocando valor)
            int current = grid[y][x].getValue();
            grid[y][x].setValue(0);

            // linha
            for (int cx = 0; cx < 9; cx++) {
                if (grid[y][cx].getValue() == value) {
                    grid[y][x].setValue(current);
                    return false;
                }
            }
            // coluna
            for (int cy = 0; cy < 9; cy++) {
                if (grid[cy][x].getValue() == value) {
                    grid[y][x].setValue(current);
                    return false;
                }
            }
            // subgrade 3x3
            int sx = (x / 3) * 3;
            int sy = (y / 3) * 3;
            for (int cy = sy; cy < sy + 3; cy++) {
                for (int cx = sx; cx < sx + 3; cx++) {
                    if (grid[cy][cx].getValue() == value) {
                        grid[y][x].setValue(current);
                        return false;
                    }
                }
            }

            grid[y][x].setValue(current);
            return true;
        }

        public boolean isComplete() {
            for (int y = 0; y < 9; y++) {
                for (int x = 0; x < 9; x++) {
                    if (grid[y][x].getValue() == 0) return false;
                }
            }
            return isValidAll();
        }

        public boolean isValidAll() {
            // valida linhas e colunas
            for (int i = 0; i < 9; i++) {
                if (!isSetValid(getRow(i)) || !isSetValid(getCol(i))) return false;
            }
            // valida 3x3
            for (int sy = 0; sy < 9; sy += 3) {
                for (int sx = 0; sx < 9; sx += 3) {
                    if (!isSetValid(getBox(sx, sy))) return false;
                }
            }
            return true;
        }

        private List<Integer> getRow(int y) {
            List<Integer> vals = new ArrayList<>();
            for (int x = 0; x < 9; x++) vals.add(grid[y][x].getValue());
            return vals;
        }
        private List<Integer> getCol(int x) {
            List<Integer> vals = new ArrayList<>();
            for (int y = 0; y < 9; y++) vals.add(grid[y][x].getValue());
            return vals;
        }
        private List<Integer> getBox(int sx, int sy) {
            List<Integer> vals = new ArrayList<>();
            for (int y = sy; y < sy + 3; y++) {
                for (int x = sx; x < sx + 3; x++) vals.add(grid[y][x].getValue());
            }
            return vals;
        }

        private boolean isSetValid(List<Integer> vals) {
            boolean[] seen = new boolean[10]; // 1..9
            for (int v : vals) {
                if (v == 0) continue; // vazio é permitido na verificação parcial
                if (seen[v]) return false;
                seen[v] = true;
            }
            return true;
        }

        public void print() {
            System.out.println();
            System.out.println("   x →  0 1 2   3 4 5   6 7 8");
            System.out.println("y");
            for (int y = 0; y < 9; y++) {
                if (y % 3 == 0) {
                    System.out.println("   ┌───────┬───────┬───────┐");
                }
                StringBuilder sb = new StringBuilder();
                sb.append(String.format("%d  │ ", y));
                for (int x = 0; x < 9; x++) {
                    int v = grid[y][x].getValue();
                    boolean fixed = grid[y][x].isFixed();
                    String cell = (v == 0 ? "." : Integer.toString(v));
                    // marca as fixas com * para visualizar
                    sb.append(fixed ? (cell + "*") : (" " + cell));
                    if (x % 3 == 2) sb.append(" │ ");
                }
                System.out.println(sb);
            }
            System.out.println("   └───────┴───────┴───────┘");
            System.out.println("Legenda: '.' vazio | '*' valor fixo");
            System.out.println();
        }

        private void checkBounds(int x, int y) {
            if (x < 0 || x > 8 || y < 0 || y > 8) {
                throw new IllegalArgumentException("Coordenadas fora do intervalo (0..8): (" + x + "," + y + ")");
            }
        }
    }

    // --------- PARSER DOS ARGUMENTOS DA DIO ---------
    static class ArgParser {
        /**
         * Espera tokens como "x,y;valor,isFixed"
         * Ex.: "0,0;4,false"
         */
        public static void applyArgsToBoard(String[] args, Board board) {
            for (String token : args) {
                token = token.trim();
                if (token.isEmpty()) continue;
                // Formato: "x,y;v,isFixed"
                try {
                    String[] parts = token.split(";");
                    String[] xy = parts[0].split(",");
                    String[] vi = parts[1].split(",");

                    int x = Integer.parseInt(xy[0]);
                    int y = Integer.parseInt(xy[1]);
                    int value = Integer.parseInt(vi[0]);
                    boolean fixed = Boolean.parseBoolean(vi[1]);

                    board.setInitial(x, y, value, fixed);
                } catch (Exception e) {
                    System.out.println("Ignorando token inválido: '" + token + "'. Erro: " + e.getMessage());
                }
            }
        }
    }

    // --------- LOOP DO JOGO ---------
    static class Game {
        private final Board board;
        private final Scanner scanner = new Scanner(System.in);

        public Game(Board board) {
            this.board = board;
        }

        public void run() {
            System.out.println("Sudoku (Java / Terminal) — digite 'help' para ver comandos.");
            board.print();

            while (true) {
                System.out.print("> ");
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split("\\s+");
                String cmd = parts[0].toLowerCase();

                try {
                    switch (cmd) {
                        case "set": { // set x y v
                            if (parts.length != 4) {
                                System.out.println("Uso: set x y v");
                                break;
                            }
                            int x = Integer.parseInt(parts[1]);
                            int y = Integer.parseInt(parts[2]);
                            int v = Integer.parseInt(parts[3]);
                            if (board.setValue(x, y, v)) {
                                board.print();
                                if (board.isComplete()) {
                                    System.out.println("Parabéns! Sudoku completo e válido! 🎉");
                                    return;
                                }
                            }
                            break;
                        }
                        case "clear": { // clear x y
                            if (parts.length != 3) {
                                System.out.println("Uso: clear x y");
                                break;
                            }
                            int x = Integer.parseInt(parts[1]);
                            int y = Integer.parseInt(parts[2]);
                            if (board.clear(x, y)) board.print();
                            break;
                        }
                        case "show": {
                            board.print();
                            break;
                        }
                        case "check": {
                            if (board.isValidAll()) {
                                System.out.println("Até aqui, a configuração é válida.");
                            } else {
                                System.out.println("Há conflitos (linha/coluna/subgrade).");
                            }
                            break;
                        }
                        case "help": {
                            printHelp();
                            break;
                        }
                        case "exit": {
                            System.out.println("Saindo. Até mais!");
                            return;
                        }
                        default:
                            System.out.println("Comando não reconhecido. Digite 'help'.");
                    }
                } catch (Exception e) {
                    System.out.println("Erro: " + e.getMessage());
                }
            }
        }

        private void printHelp() {
            System.out.println("""
                Comandos:
                  set x y v    -> coloca valor v (1..9) na posição (x,y)
                  clear x y    -> limpa a posição (x,y) se não for fixa
                  show         -> mostra o tabuleiro
                  check        -> valida linhas, colunas e subgrades
                  help         -> mostra este menu
                  exit         -> sai do jogo

                Observações:
                  - Coordenadas são 0-based (x: 0..8, y: 0..8).
                  - Valores fixos (marcados com *) não podem ser alterados/limpos.
                """);
        }
    }

    // --------- PUZZLE PADRÃO (o da DIO) ---------
    private static final String DEFAULT_ARGS = """
0,0;4,false 1,0;7,false 2,0;9,true 3,0;5,false 4,0;8,true 5,0;6,true 6,0;2,true 7,0;3,false 8,0;1,false
0,1;1,false 1,1;3,true 2,1;5,false 3,1;4,false 4,1;7,true 5,1;2,false 6,1;8,false 7,1;9,true 8,1;6,true
0,2;2,false 1,2;6,true 2,2;8,false 3,2;9,false 4,2;1,true 5,2;3,false 6,2;7,false 7,2;4,false 8,2;5,true
0,3;5,true 1,3;1,false 2,3;3,true 3,3;7,false 4,3;6,false 5,3;4,false 6,3;9,false 7,3;8,true 8,3;2,false
0,4;8,false 1,4;9,true 2,4;7,false 3,4;1,true 4,4;2,true 5,4;5,true 6,4;3,false 7,4;6,true 8,4;4,false
0,5;6,false 1,5;4,true 2,5;2,false 3,5;3,false 4,5;9,false 5,5;8,false 6,5;1,true 7,5;5,false 8,5;7,true
0,6;7,true 1,6;5,false 2,6;4,false 3,6;2,false 4,6;3,true 5,6;9,false 6,6;6,false 7,6;1,true 8,6;8,false
0,7;9,true 1,7;8,true 2,7;1,false 3,7;6,false 4,7;4,true 5,7;7,false 6,7;5,false 7,7;2,true 8,7;3,false
0,8;3,false 1,8;2,false 2,8;6,true 3,8;8,true 4,8;5,true 5,8;1,false 6,8;4,true 7,8;7,false 8,8;9,false
""";

    // --------- MAIN ---------
    public static void main(String[] args) {
        Board board = new Board();

        if (args != null && args.length > 0) {
            // Usa os argumentos passados no run
            ArgParser.applyArgsToBoard(args, board);
        } else {
            // Se não passar nada, carrega o puzzle padrão (o da descrição)
            String[] tokens = DEFAULT_ARGS.trim().split("\\s+");
            ArgParser.applyArgsToBoard(tokens, board);
        }

        new Game(board).run();
    }
}
