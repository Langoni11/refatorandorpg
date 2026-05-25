import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== INICIANDO O MOTOR DE RPG REFATORADO ===\n");

        // Missão 1: Singleton
        System.out.println("--- Missão 1: Singleton ---");
        ConexaoServidorRio conexao = ConexaoServidorRio.getInstancia();
        conexao.sincronizarDados();
        System.out.println();

        // Missão 2 e 7: Builder e State
        System.out.println("--- Missão 2 e 7: Builder e State ---");
        Personagem heroi = new Personagem.PersonagemBuilder("Arthas", "Paladino", 80)
                .comMontaria()
                .comGabi()
                .build();
        
        System.out.print("Estado Vivo: ");
        heroi.atacar();
        
        heroi.setEstado(new EstadoAtordoado());
        System.out.print("Estado Atordoado: ");
        heroi.atacar();
        
        heroi.setEstado(new EstadoMorto());
        System.out.print("Estado Morto: ");
        heroi.atacar();
        System.out.println();

        // Missão 3: Adapter
        System.out.println("--- Missão 3: Adapter ---");
        SistemaGuildaAPI apiAntiga = new SistemaGuildaAPI();
        GuildaTarget adaptadorGuilda = new AdaptadorGuildaAPI(apiAntiga, "Servidor BR-Rio");
        adaptadorGuilda.adicionarMembro(heroi.getNome());
        System.out.println();

        // Missão 4: Facade
        System.out.println("--- Missão 4: Facade ---");
        MasmorraFacade masmorra = new MasmorraFacade();
        masmorra.iniciarMasmorra();
        System.out.println();

        // Missão 5: Strategy
        System.out.println("--- Missão 5: Strategy ---");
        MotorDeCombate motor = new MotorDeCombate();
        double poderDeAtaque = 100.0;
        
        System.out.println("Dano Rogue: " + motor.calcularDanoBase(new DanoRogue(), poderDeAtaque));
        System.out.println("Dano Priest: " + motor.calcularDanoBase(new DanoShadowPriest(), poderDeAtaque));
        System.out.println("Dano Shaman: " + motor.calcularDanoBase(new DanoEnhancementShaman(), poderDeAtaque));
        System.out.println();

        // Missão 6: Observer
        System.out.println("--- Missão 6: Observer ---");
        motor.inscreverObservador(new TelaGameOver());
        motor.inscreverObservador(new LogServidor());
        motor.inscreverObservador(new SistemaConquistas());

        motor.processarMorte(heroi);
        
        System.out.println("\n=== FIM DA EXECUÇÃO ===");
    }
}

// ============================================================================
// CLASSES E INTERFACES DO SISTEMA (Sem o 'public' para rodarem no mesmo arquivo)
// ============================================================================

// --- Missão 1: Singleton ---
class ConexaoServidorRio {
    private static ConexaoServidorRio instancia;

    private ConexaoServidorRio() {
        System.out.println("[REDE] Nova conexão pesada estabelecida com o servidor do Rio de Janeiro...");
    }

    public static ConexaoServidorRio getInstancia() {
        if (instancia == null) {
            instancia = new ConexaoServidorRio();
        }
        return instancia;
    }

    public void sincronizarDados() {
        System.out.println("Dados sincronizados com o banco de dados do servidor.");
    }
}

// --- Missão 2 e 7: Builder e State ---
interface EstadoPersonagem {
    void atacar(Personagem p);
}

class EstadoVivo implements EstadoPersonagem {
    public void atacar(Personagem p) {
        System.out.println(p.getNome() + " ataca o inimigo com força total!");
    }
}

class EstadoAtordoado implements EstadoPersonagem {
    public void atacar(Personagem p) {
        System.out.println(p.getNome() + " está tonto e não consegue atacar!");
    }
}

class EstadoMorto implements EstadoPersonagem {
    public void atacar(Personagem p) {
        System.out.println("Personagens mortos não atacam.");
    }
}

class Personagem {
    private String nome;
    private String classe;
    private int nivel;
    private boolean temMontariaVoadora;
    private boolean companheiroGabi;
    private boolean companheiroGigi;
    private EstadoPersonagem estadoAtual;

    private Personagem(PersonagemBuilder builder) {
        this.nome = builder.nome;
        this.classe = builder.classe;
        this.nivel = builder.nivel;
        this.temMontariaVoadora = builder.temMontariaVoadora;
        this.companheiroGabi = builder.companheiroGabi;
        this.companheiroGigi = builder.companheiroGigi;
        this.estadoAtual = new EstadoVivo(); 
    }

    public String getNome() { return nome; }
    public void setEstado(EstadoPersonagem novoEstado) { this.estadoAtual = novoEstado; }
    public void atacar() { estadoAtual.atacar(this); }

    public static class PersonagemBuilder {
        private String nome;
        private String classe;
        private int nivel;
        private boolean temMontariaVoadora = false;
        private boolean companheiroGabi = false;
        private boolean companheiroGigi = false;

        public PersonagemBuilder(String nome, String classe, int nivel) {
            this.nome = nome;
            this.classe = classe;
            this.nivel = nivel;
        }

        public PersonagemBuilder comMontaria() { this.temMontariaVoadora = true; return this; }
        public PersonagemBuilder comGabi() { this.companheiroGabi = true; return this; }
        public PersonagemBuilder comGigi() { this.companheiroGigi = true; return this; }
        public Personagem build() { return new Personagem(this); }
    }
}

// --- Missão 3: Adapter ---
class SistemaGuildaAPI {
    public void addPlayerToGuildLegacy(String serverName, String playerName) {
        System.out.println("[API Antiga] " + playerName + " adicionado à guilda no servidor " + serverName);
    }
}

interface GuildaTarget {
    void adicionarMembro(String nomePersonagem);
}

class AdaptadorGuildaAPI implements GuildaTarget {
    private SistemaGuildaAPI apiLegada;
    private String nomeServidor;

    public AdaptadorGuildaAPI(SistemaGuildaAPI apiLegada, String nomeServidor) {
        this.apiLegada = apiLegada;
        this.nomeServidor = nomeServidor;
    }

    @Override
    public void adicionarMembro(String nomePersonagem) {
        apiLegada.addPlayerToGuildLegacy(nomeServidor, nomePersonagem);
    }
}

// --- Missão 4: Facade (e seus Mocks) ---
class MotorDeAudio {
    public void tocarMusica(String m) { System.out.println("Tocando: " + m); }
}

class CarregadorDeCenario {
    public void carregar(String c) { System.out.println("Cenário: " + c + " carregado."); }
}

class GeradorDeMonstros {
    public void invocar(int q) { System.out.println(q + " monstros invocados."); }
}

class MasmorraFacade {
    private MotorDeAudio audio;
    private CarregadorDeCenario cenario;
    private GeradorDeMonstros monstros;

    public MasmorraFacade() {
        this.audio = new MotorDeAudio();
        this.cenario = new CarregadorDeCenario();
        this.monstros = new GeradorDeMonstros();
    }

    public void iniciarMasmorra() {
        System.out.println("--- Iniciando Masmorra ---");
        audio.tocarMusica("boss_theme.mp3");
        cenario.carregar("Caverna do Dragão");
        monstros.invocar(10);
    }
}

// --- Missão 5 e 6: Strategy e Observer (e seus Mocks) ---
interface EstrategiaDano { double calcularDano(double p); }
class DanoRogue implements EstrategiaDano { public double calcularDano(double p) { return (p * 1.5) + 20; } }
class DanoShadowPriest implements EstrategiaDano { public double calcularDano(double p) { return (p * 1.2) + 50; } }
class DanoEnhancementShaman implements EstrategiaDano { public double calcularDano(double p) { return p * 1.8; } }

interface ObservadorMorte { void aoMorrer(Personagem p); }
class TelaGameOver implements ObservadorMorte { public void aoMorrer(Personagem p) { System.out.println("[Tela] Exibindo Game Over para " + p.getNome()); } }
class LogServidor implements ObservadorMorte { public void aoMorrer(Personagem p) { System.out.println("[Log] Morte de " + p.getNome() + " registrada."); } }
class SistemaConquistas implements ObservadorMorte { public void aoMorrer(Personagem p) { System.out.println("[Conquistas] Verificando penalidades..."); } }

class MotorDeCombate {
    private List<ObservadorMorte> observadores = new ArrayList<>();

    public double calcularDanoBase(EstrategiaDano estrategia, double poderDeAtaque) {
        return estrategia.calcularDano(poderDeAtaque);
    }

    public void inscreverObservador(ObservadorMorte obs) {
        observadores.add(obs);
    }

    public void processarMorte(Personagem personagem) {
        System.out.println("\n>>> O personagem " + personagem.getNome() + " morreu em combate! <<<");
        for (ObservadorMorte obs : observadores) {
            obs.aoMorrer(personagem);
        }
    }
}