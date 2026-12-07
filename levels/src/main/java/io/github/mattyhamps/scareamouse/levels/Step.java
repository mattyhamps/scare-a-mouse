package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Animal;

/** One planned step of the chain. */
final class Step {
    final Recipe.Trick trick;
    final Animal runner;   // the chain animal placed by this step (the blocker for WAITING_RUNNER)
    final Animal next;     // FREEZE_RELEASE / WAITING_RUNNER: the animal that bolts afterwards
    final Animal guard;    // FREEZE_RELEASE / WAITING_RUNNER: the static predator that holds it
    // WAITING_RUNNER on the animal a freeze just released: no new runner is placed; the released animal
    // is the blocker the waiting runner is stuck behind (two tricks in one short chain).
    final boolean attached;

    Step(Recipe.Trick trick, Animal runner, Animal next, Animal guard) {
        this(trick, runner, next, guard, false);
    }

    Step(Recipe.Trick trick, Animal runner, Animal next, Animal guard, boolean attached) {
        this.trick = trick;
        this.runner = runner;
        this.next = next;
        this.guard = guard;
        this.attached = attached;
    }
}
