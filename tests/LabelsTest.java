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
   same("",Labels.clean("")); same("",Labels.clean("Inventada")); same("Vieja",Labels.clean("Vieja · Inventada"));
   same("Activa",Labels.clean("Activa · Activa")); same("Activa · En pausa",Labels.clean("En pausa · Activa"));
   if(Labels.MEANINGS.length!=Labels.ALL.length)throw new AssertionError("etiqueta sin explicación");
   System.out.println("10 label checks passed");
 }
 static void same(String expected,String actual){ if(!expected.equals(actual))throw new AssertionError(actual); }
}
