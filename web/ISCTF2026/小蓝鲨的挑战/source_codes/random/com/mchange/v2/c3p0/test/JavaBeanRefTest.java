/*
 * Decompiled with CFR 0.152.
 */
package com.mchange.v2.c3p0.test;

import com.mchange.v2.c3p0.ComboPooledDataSource;
import com.mchange.v2.c3p0.impl.C3P0JavaBeanObjectFactory;
import com.mchange.v2.naming.JavaBeanObjectFactory;
import java.util.Hashtable;
import javax.naming.Context;
import javax.naming.Name;
import javax.naming.Reference;

public final class JavaBeanRefTest {
    public static void main(String[] argv) {
        try {
            ComboPooledDataSource cpds = new ComboPooledDataSource();
            Reference ref = cpds.getReference();
            ComboPooledDataSource cpdsJBOF = (ComboPooledDataSource)new JavaBeanObjectFactory().getObjectInstance((Object)ref, (Name)null, (Context)null, (Hashtable)null);
            ComboPooledDataSource cpdsCJBOF = (ComboPooledDataSource)new C3P0JavaBeanObjectFactory().getObjectInstance((Object)ref, (Name)null, (Context)null, (Hashtable)null);
            System.err.println("cpds: " + cpds);
            System.err.println("cpdsJBOF: " + cpdsJBOF);
            System.err.println("cpdsCJBOF: " + cpdsCJBOF);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    private JavaBeanRefTest() {
    }
}

