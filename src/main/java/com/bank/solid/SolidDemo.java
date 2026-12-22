package com.bank.solid;

import com.bank.solid.dip.DipDemo;
import com.bank.solid.isp.IspDemo;
import com.bank.solid.lsp.LspDemo;
import com.bank.solid.ocp.OcpDemo;
import com.bank.solid.srp.SrpDemo;

/**
 * Master runner executing all five SOLID Before/After demonstrations in sequence.
 */
public class SolidDemo {

    public static void main(String[] args) {
        run();
    }

    public static void run() {
        System.out.println("\n============================================================");
        System.out.println("  MODULE 6: SOLID PRINCIPLES (BEFORE vs. AFTER)");
        System.out.println("============================================================");
        SrpDemo.run();
        OcpDemo.run();
        LspDemo.run();
        IspDemo.run();
        DipDemo.run();
    }
}
