package io.github.d4vram369.updateit;
public class QuotaTest {
 public static void main(String[] args) {
   long hour=3_600_000L, now=1_000*hour;
   String log="";
   for(int i=0;i<Quota.MAX;i++){ check(Quota.left(log,now+i*hour)==Quota.MAX-i); log=Quota.use(log,now+i*hour); }
   check(Quota.left(log,now+4*hour)==0);
   check(Quota.next(log)==now+24*hour);
   check(Quota.left(log,now+24*hour-1)==0);
   check(Quota.left(log,now+24*hour)==1);
   // Atrasar el reloj no concede intentos nuevos y un dato dañado no bloquea para siempre.
   check(Quota.left(log,now-hour)==0);
   check(Quota.left("x,,"+now,now)==Quota.MAX-1);
   System.out.println("quota checks passed");
 }
 static void check(boolean ok){ if(!ok)throw new AssertionError(); }
}
