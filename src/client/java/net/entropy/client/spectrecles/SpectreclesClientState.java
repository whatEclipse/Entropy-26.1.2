package net.entropy.client.spectrecles;

import net.entropy.registry.EntropyItems;

public final class SpectreclesClientState {
    public static boolean isPlayerUsingLens() {
        return SpectreclesHelper.isPlayerUsingLens(EntropyItems.STEGANOGRAPHIC_LENS);
    }

    private SpectreclesClientState() {}
}