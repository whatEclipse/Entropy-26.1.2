package net.entropy.effects;

import java.util.List;

public final class ObscurityText {
    public static final List<String> WORDS = List.of("betwixt","distrustful","doubtful","dubious","hesitant","indecisive","mistrustful","shaky","skeptical","suspicious","unassured","uncertain","unclear","unconvinced","undecided","unsure","untrustworthy","unwilling","wary","wavering");

    private ObscurityText() {}

    public static String getObscuredKey(int seed) {
        return "entropy.obscurity." + WORDS.get(Math.floorMod(seed / 4, WORDS.size()));
    }
}
