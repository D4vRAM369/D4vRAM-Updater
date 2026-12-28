package io.github.d4vram369.updateit;
public class LabelsTest {
 public static void main(String[] args) {
   boolean[] chosen=new boolean[Labels.ALL.length];
   same("",Labels.join(chosen));
   chosen[0]=chosen[3]=true;
   String saved=Labels.join(chosen);
   same("Activa · En pausa",saved);
   if(!java.util.Arrays.equals(chosen,Labels.chosen(saved)))throw new AssertionError("ida y vuelta");
   // «Activa» no debe marcarse porque su texto aparezca dentro de otra etiqueta.
   boolean[] inactive=Labels.chosen("Mantenimiento inactivo");
   if(inactive[0]||!inactive[2])throw new AssertionError("coincidencia parcial");
   valid("",true); valid("Vieja",true); valid("Activa · En pausa",true);
   valid("Inventada",false); valid("Activa · Activa",false); valid("Activa · ",false); valid("En pausa · Activa",false);
   System.out.println("11 label checks passed");
 }
 static void same(String expected,String actual){ if(!expected.equals(actual))throw new AssertionError(actual); }
 static void valid(String value,boolean expected){ if(Labels.valid(value)!=expected)throw new AssertionError(value); }
}
