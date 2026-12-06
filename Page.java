package com.healthcare.ui;

import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/** One screen inside a dashboard. refresh() reloads it from the database. */
public abstract class Page extends JPanel {
    protected Page() {
        super(new BorderLayout(0, 16));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
    }

    public abstract void refresh();
}
