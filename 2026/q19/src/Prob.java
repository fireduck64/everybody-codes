import java.io.FileInputStream;
import java.util.*;
import java.io.File;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import org.magicwerk.brownies.collections.BigList;

import com.microsoft.z3.*;


public class Prob
{

  public static void main(String args[]) throws Exception
  {
    new Prob();
  }
  public Prob()
    throws Exception
  {
    for(File f : new File(System.getProperty("user.dir")).listFiles())
    {
      if (f.getName().endsWith(".p1"))
      {
        System.out.println("Part 1 - " + f.getName() + ":");
        System.out.println(Part1(new Scanner(new FileInputStream(f))));
      }
    }

    for(File f : new File(System.getProperty("user.dir")).listFiles())
    {
      if (f.getName().endsWith(".p2"))
      {
        System.out.println("Part 2 - " + f.getName() + ":");
        System.out.println(Part2(new Scanner(new FileInputStream(f))));
      }
    }

    for(File f : new File(System.getProperty("user.dir")).listFiles())
    {
      if (f.getName().endsWith(".p3"))
      {
        System.out.println("Part 3 - " + f.getName() + ":");
        System.out.println(Part3(new Scanner(new FileInputStream(f))));
      }

    }

  }

  Random rnd=new Random();

  char combine(char a, char b)
  {
    if (a == b) return a;

    LinkedList<Character> lst = new LinkedList<>();
    lst.add(a);
    lst.add(b);
    Collections.sort(lst);

    String s = Str.listtos(lst);

    if (a=='K') return 'K';
    if (b=='K') return 'K';

    if (s.equals("CM")) return 'B';
    if (s.equals("CY")) return 'G';
    if (s.equals("MY")) return 'R';

    E.er(s);

    return '?';

  }

  public String Part1(Scanner scan)
  {
    Map2D<Character> s1 = new Map2D<Character>('.');
    MapLoad.loadMap(s1, scan);
    Map2D<Character> s2 = new Map2D<Character>('.');
    MapLoad.loadMap(s2, scan);

    Map2D<Character> out = new Map2D<Character>('.');

    for(Point a : s1.getAllPoints())
    {
      char za = s1.get(a);
      char zb = s2.get(a);

      out.set(a, combine(za,zb));

    }

    //s1.print();
    //s2.print();

    //out.print();

    LinkedList<Long> vals = new LinkedList<>();
    vals.addAll(out.getCounts().values());
    Collections.sort(vals);

    long sum = 1;
    for(int i=0; i<3; i++)
    {
      sum *= vals.  pollLast();
    }
    return "" + sum;
  }

  TreeSet<String> getAllMap(String k, String f, String t)
  {
    TreeSet<String> set = new TreeSet<>();

    if (f.length() == 0)
    {
      set.add(k);
      return set;
    }

    char from = f.charAt(0);
    for(int i =0; i<t.length(); i++)
    {
      char to = t.charAt(i);
      if (k.indexOf(to) < 0)
      {
        String s2 = k + to;
        for(String s3 : getAllMap(s2, f.substring(1), t))
        {
          set.add(s3);
        }
      }

    }

    return set;


  }

  public String Part2(Scanner scan)
  {
    Map2D<Character> s1 = new Map2D<Character>('.');
    MapLoad.loadMap(s1, scan);
    Map2D<Character> s2 = new Map2D<Character>('.');
    MapLoad.loadMap(s2, scan);

    String src = "1234";

    TreeSet<String> mappings = getAllMap("",src, "CMYK");
    System.out.println(mappings);
    long high = 0;

    for(String mapping : mappings)
    {
      TreeMap<Character, Character> mm = new TreeMap<>();
      for(int i=0; i<src.length(); i++)
      {
         mm.put(src.charAt(i), mapping.charAt(i));
      }

      Map2D<Character> out = new Map2D<Character>('.');

      for(Point a : s1.getAllPoints())
      {
        char za = s1.get(a);
        char zb = s2.get(a);
        char zc = mm.get(zb);

        out.set(a, combine(za,zc));
      }

      //s1.print();
      //s2.print();

      //out.print();

      LinkedList<Long> vals = new LinkedList<>();
      vals.addAll(out.getCounts().values());
      Collections.sort(vals);

      long sum = 1;
      for(int i=0; i<3; i++)
      {
        sum *= vals.  pollLast();
      }
      high = Math.max(high, sum);
    }
    return "" + high;

  }
  public String Part3(Scanner scan)
  {
    Map2D<Character> s1 = new Map2D<Character>('.');
    MapLoad.loadMap(s1, scan);

    TreeMap<Character, Long> counts = new TreeMap<>();

    counts.putAll(s1.getCounts());
    System.out.println(counts);

    long p3 = P3Rec(counts, new TreeMap<Character, Long>());
		//long p3 = Z3Solve(counts);

    return "" + p3;
  }


  HashMap<String, Long> memo=new HashMap<>();

  long Z3Solve(Map<Character, Long> counts_in)
  {
    long in_c = 0L; if (counts_in.containsKey('C')) in_c = counts_in.get('C');
    long in_m = 0L; if (counts_in.containsKey('M')) in_m = counts_in.get('M');
    long in_y = 0L; if (counts_in.containsKey('Y')) in_y = counts_in.get('Y');
    long in_k = 0L; if (counts_in.containsKey('K')) in_k = counts_in.get('K');

    if (counts_in.size() > 4) E.er();

    Context ctx = new Context();
	  Optimize opt = ctx.mkOptimize();

    IntNum i_k = ctx.mkInt(in_k); // -> K
    IntNum i_c = ctx.mkInt(in_c); // -> C, B, G
    IntNum i_m = ctx.mkInt(in_m); // -> M, B, R
    IntNum i_y = ctx.mkInt(in_y); // -> Y, G, R

    //IntExpr o_c = ctx.mkIntConst("o_c"); 
    //IntExpr o_m = ctx.mkIntConst("o_m");
    //IntExpr o_y = ctx.mkIntConst("o_y");
    IntExpr o_r = ctx.mkIntConst("o_r");
    IntExpr o_g = ctx.mkIntConst("o_g");
    IntExpr o_b = ctx.mkIntConst("o_b");

		// C conversions
		//IntExpr c_c = ctx.mkIntConst("c_c");
		IntExpr c_b = ctx.mkIntConst("c_b");
    IntExpr c_g = ctx.mkIntConst("c_g");
		//opt.Add(ctx.mkGe(c_c, ctx.mkInt(0)));
		opt.Add(ctx.mkGe(c_b, ctx.mkInt(0)));
		opt.Add(ctx.mkGe(c_g, ctx.mkInt(0)));
		opt.Add(ctx.mkEq(i_c, ctx.mkAdd(c_b, c_g)));


		// M conversions
		//IntExpr m_m = ctx.mkIntConst("m_m");
		IntExpr m_b = ctx.mkIntConst("m_b");
    IntExpr m_r = ctx.mkIntConst("m_r");
		//opt.Add(ctx.mkGe(m_m, ctx.mkInt(0)));
		opt.Add(ctx.mkGe(m_b, ctx.mkInt(0)));
		opt.Add(ctx.mkGe(m_r, ctx.mkInt(0)));
		opt.Add(ctx.mkEq(i_m, ctx.mkAdd(m_b, m_r)));

		// Y conversions
		//IntExpr y_y = ctx.mkIntConst("y_y");
		IntExpr y_g = ctx.mkIntConst("y_g");
    IntExpr y_r = ctx.mkIntConst("y_r");
		//opt.Add(ctx.mkGe(y_y, ctx.mkInt(0)));
		opt.Add(ctx.mkGe(y_g, ctx.mkInt(0)));
		opt.Add(ctx.mkGe(y_r, ctx.mkInt(0)));
		opt.Add(ctx.mkEq(i_y, ctx.mkAdd(y_g, y_r)));

		//opt.Add(ctx.mkEq( o_c, c_c ));
		//opt.Add(ctx.mkEq( o_m, m_m ));
		//opt.Add(ctx.mkEq( o_y, y_y ));
    opt.Add(ctx.mkEq( o_r, ctx.mkAdd(m_r, y_r)));
    opt.Add(ctx.mkEq( o_g, ctx.mkAdd(c_g, y_g)));
    opt.Add(ctx.mkEq( o_b, ctx.mkAdd(c_b, m_b)));

    //RealExpr t = ctx.mkRealConst("t");

		IntExpr[] vars = { i_k, o_r, o_g, o_b};

		IntExpr m = ctx.mkIntConst("max_val");

		List<BoolExpr> constraints = new ArrayList<>();
		for (int i = 0; i < vars.length; i++) {
				for (int j = i + 1; j < vars.length; j++) {
						for (int k = j + 1; k < vars.length; k++) {
								ArithExpr<IntSort> product = ctx.mkMul(vars[i], vars[j], vars[k]);
								constraints.add(ctx.mkLe(m, product));
						}
				}
		}

		opt.Add(ctx.mkOr(constraints.toArray(new BoolExpr[0])));
		System.out.println("Meow");
		Optimize.Handle<IntSort> maxHandle = opt.MkMaximize(m);
		System.out.println("Meowm");
    
		if (opt.Check() == Status.SATISFIABLE) 
		{
    	System.out.println("Model:\n" + opt.getModel());
    	System.out.println("Max: " + maxHandle.getValue());
			//return maxHandle.getValue();
    }

		E.er();
		return 0;



  }

  long P3Rec(SortedMap<Character, Long> counts_in, TreeMap<Character, Long> counts_out)
  {
    String key = "" + counts_in + "//" + counts_out;
    //System.out.println(key);

    if (memo.containsKey(key)) 
    {
      System.out.print(".");
      return memo.get(key);
    }


    if (counts_in.containsKey('K'))
    {
      add(counts_out, 'K', counts_in.get('K'));
      counts_in.remove('K');
      return P3Rec(counts_in, counts_out);
    }

    if (counts_in.size() == 0)
    {

      LinkedList<Long> vals = new LinkedList<>();
      vals.addAll(counts_out.values());
      Collections.sort(vals);
      if (vals.size() < 3) return 0L;

      long sum = 1;
      for(int i=0; i<3; i++)
      {
        sum *= vals.pollLast();
      }
      return sum;
    }

    char in_char = counts_in.firstKey();
    long in_cnt_l = counts_in.get(in_char);
    int in_cnt = (int) in_cnt_l;

    TreeMap<Character, Long> counts_in_rem=new TreeMap<>();
    counts_in_rem.putAll(counts_in);
    counts_in_rem.remove(in_char);

    if (counts_in_rem.size() == counts_in.size()) E.er();

    long high = 0;

    for(long i=0; i<=in_cnt; i+=3)
    for(long j=0; j+i<=in_cnt; j+=3)
    //for(int x =0; x<1000; x++)
    {
      //int i = rnd.nextInt(in_cnt);
      //long j = rnd.nextInt(in_cnt - i);
      long k = in_cnt - i - j;
      if (in_cnt != i + j + k) E.er();

			if (in_char=='C') if (i != 0) continue;
			if (in_char=='M') if (j != 0) continue;
			if (in_char=='Y') if (k != 0) continue;

      TreeMap<Character, Long> counts_out2 = new TreeMap<>();
      counts_out2.putAll(counts_out);
      for(char z : counts_out.keySet())
      {
        counts_out2.put(z, counts_out.get(z));
      }
      //String options = "CMY";

      add(counts_out2, combine(in_char, 'C'), i);
      add(counts_out2, combine(in_char, 'M'), j);
      add(counts_out2, combine(in_char, 'Y'), k);

      if (in_char =='C')
      {
        System.out.println(key + " " + high);
      }
      high = Math.max(high, P3Rec(counts_in_rem, counts_out2));

    }
    memo.put(key, high);

    return high;

  }

  public void add(Map<Character, Long> m, char z, long cnt)
  {
    if (!m.containsKey(z)) m.put(z,0L);

    m.put(z, m.get(z) + cnt);

  }
}
