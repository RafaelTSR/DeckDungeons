package ui.componentes;

import core.atores.*;
import core.atores.aventureiros.*;
import core.efeitos.buffs.Buff;
import core.efeitos.condicoes.Condicao;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import ui.util.CarregadorImagem;

/** Representação visual de um ator; não guarda uma segunda vida. */
public final class AtorView extends VBox {
    private final Ator ator;
    private final ProgressBar vida = new ProgressBar();
    private final Label stats = new Label();
    private final Label buffs = new Label();
    private final Label recursos = new Label();

    public AtorView(Ator ator) {
        this.ator = ator;
        setSpacing(4);
        setAlignment(Pos.CENTER);
        setMaxWidth(240);
        getStyleClass().add("actor");
        Label nome = new Label(ator.getNome());
        nome.getStyleClass().add("actor-name");
        nome.setWrapText(true);
        vida.setPrefWidth(170);
        buffs.getStyleClass().add("buff");
        buffs.setWrapText(true);
        buffs.setMaxHeight(42);
        ImageView arte = CarregadorImagem.criarView(caminho(ator), 112, 112);
        getChildren().addAll(nome, vida, stats, arte, buffs, recursos);
        atualizar();
    }

    // Os nomes dos arquivos correspondem aos assets enviados pelo usuário.
    private String caminho(Ator a) {
        if (a instanceof Guerreiro) return "/assets/personagens/guerreiro.png";
        if (a instanceof Mago) return "/assets/personagens/mago.png";
        if (a instanceof Clerigo) return "/assets/personagens/clerigo.png";
        String nome = a.getNome();
        String arquivo = nome.startsWith("Arthur") ? "arthur" : nome.contains("Chefe") ? "chefe"
                : nome.equals("Bugbear") ? "bugbear" : nome.equals("Hobgoblin") ? "hobgoblin" : "goblin";
        return "/assets/inimigos/" + arquivo + ".png";
    }

    /** Consulta novamente o objeto real após uma ação. */
    public void atualizar() {
        vida.setProgress((double) ator.getVida() / ator.getVidaMaxima());
        stats.setText("PV " + ator.getVida() + "/" + ator.getVidaMaxima() + " | CA " + ator.getCA());
        StringBuilder texto = new StringBuilder();
        for (Buff b : ator.getBuffs()) {
            if (!b.ativo()) continue;
            if (texto.length() > 0) texto.append(" · ");
            texto.append(b instanceof Condicao c ? c.getNome() : b.getClass().getSimpleName());
            if (b.getTurnosRestantes() >= 0) texto.append(" ").append(b.getTurnosRestantes()).append("t");
            if (b.getUsosRestantes() >= 0) texto.append(" ").append(b.getUsosRestantes()).append("u");
        }
        buffs.setText(texto.length() == 0 ? "Sem buffs" : texto.toString());
        buffs.setTooltip(new Tooltip(buffs.getText()));
        if (ator instanceof Heroi h) recursos.setText("PA " + h.getPA() + " | Nv " + h.getNivel() + " | XP " + h.getXp());
        setOpacity(ator.estaVivo() ? 1 : .35);
    }
}
