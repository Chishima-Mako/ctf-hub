/*
 * Decompiled with CFR 0.152.
 */
package com.mchange.v2.c3p0.impl;

import com.mchange.v2.sql.filter.FilterResultSet;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Set;

final class SnatchFromSetResultSet
extends FilterResultSet {
    Set activeResultSets;

    SnatchFromSetResultSet(Set activeResultSets) {
        this.activeResultSets = activeResultSets;
    }

    @Override
    public synchronized void setInner(ResultSet inner) {
        this.inner = inner;
        this.activeResultSets.add(inner);
    }

    @Override
    public synchronized void close() throws SQLException {
        this.inner.close();
        this.activeResultSets.remove(this.inner);
        this.inner = null;
    }
}

