package nangorblast.map.tile;

import java.util.function.Predicate;

import nangorblast.common.Position;

public class GateTile extends Tile {
    public static final char SYMBOL_CLOSED = 'G';
    public static final char SYMBOL_OPEN = 'g';

    private GateState state = GateState.CLOSED;
    private boolean closeRequested = false;

    public GateTile(Position position) {
        super(position);
    }

    public synchronized GateState getState() {
        return state;
    }

    /** true kalau udah disuruh nutup tapi tile-nya masih ditempatin */
    public synchronized boolean isClosePending() {
        return closeRequested;
    }

    public synchronized void open() {
        state = GateState.OPEN;
        closeRequested = false;
    }

    /** Nutupnya beneran di tryClose */
    public synchronized void requestClose() {
        if (state == GateState.OPEN) {
            closeRequested = true;
        }
    }

    /** Nutup kalau udah diminta dan tile-nya kosong */
    public synchronized boolean tryClose(Predicate<Position> occupied) {
        if (!closeRequested || occupied.test(getPosition())) {
            return false;
        }
        state = GateState.CLOSED;
        closeRequested = false;
        return true;
    }

    @Override
    public synchronized boolean isWalkable() {
        return state == GateState.OPEN;
    }

    @Override
    public synchronized boolean stopsExplosion() {
        return state == GateState.CLOSED;
    }

    @Override
    public synchronized char getSymbol() {
        return state == GateState.OPEN ? SYMBOL_OPEN : SYMBOL_CLOSED;
    }

    @Override
    public synchronized void reset() {
        state = GateState.CLOSED;
        closeRequested = false;
    }
}
