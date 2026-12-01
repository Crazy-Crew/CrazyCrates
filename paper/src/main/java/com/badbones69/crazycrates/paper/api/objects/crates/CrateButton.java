package com.badbones69.crazycrates.paper.api.objects.crates;

import com.badbones69.crazycrates.paper.api.objects.buttons.Button;
import org.jspecify.annotations.NullMarked;

import java.util.List;

@NullMarked
public class CrateButton {

    private final Button button;
    private final List<Integer> slots;

    public CrateButton(final Button button, final List<Integer> slots) {
        this.button = button;
        this.slots = slots;
    }

    public final Button getButton() {
        return this.button;
    }

    public final List<Integer> getSlots() {
        return this.slots;
    }
}