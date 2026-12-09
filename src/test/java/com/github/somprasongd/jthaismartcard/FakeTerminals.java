package com.github.somprasongd.jthaismartcard;

import com.github.somprasongd.jthaismartcard.transport.CardSession;
import com.github.somprasongd.jthaismartcard.transport.ReaderTerminal;
import com.github.somprasongd.jthaismartcard.transport.TerminalSource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Test helper: a fixed list of readers. */
final class FakeTerminals implements TerminalSource {

    private final List<ReaderTerminal> terminals;
    private CardReadException listFailure;

    FakeTerminals(ReaderTerminal... terminals) {
        this.terminals = new ArrayList<ReaderTerminal>(Arrays.asList(terminals));
    }

    FakeTerminals failing(CardReadException failure) {
        this.listFailure = failure;
        return this;
    }

    @Override
    public List<ReaderTerminal> list() {
        if (listFailure != null) {
            throw listFailure;
        }
        return new ArrayList<ReaderTerminal>(terminals);
    }

    /** A reader without a card. */
    static ReaderTerminal emptyReader(final String name) {
        return new ReaderTerminal() {
            @Override
            public String getName() {
                return name;
            }

            @Override
            public boolean isCardPresent() {
                return false;
            }

            @Override
            public CardSession connect() {
                throw new NoCardException("No card in the reader " + name);
            }
        };
    }

    /** A reader that fails when it is asked whether it holds a card. */
    static ReaderTerminal brokenReader(final String name) {
        return new ReaderTerminal() {
            @Override
            public String getName() {
                return name;
            }

            @Override
            public boolean isCardPresent() {
                throw new CardReadException("reader unplugged");
            }

            @Override
            public CardSession connect() {
                throw new CardReadException("reader unplugged");
            }
        };
    }
}
