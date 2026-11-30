import java.io.FileInputStream;
import java.util.*;
import java.io.File;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import org.magicwerk.brownies.collections.BigList;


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

  // Transitions
  // -+
  // 56
  // 17
  // 68
  // 
  // in place
  // 23
  // 89
  // 17
  // 06

  TreeMap<Character, TreeSet<Character> > downs=new TreeMap<>();
  TreeMap<Character, TreeSet<Character> > ups=new TreeMap<>();
  TreeMap<Character, TreeSet<Character> > inplace =new TreeMap<>();

  public void popTrans()
  {
    popUp('5','6');
    popUp('5','9');
    popUp('1','7');
    popUp('6','8');
    popUp('A','8');
    popUp('-','+');
    popUp('9','8');
    popUp('3','9');
    popUp('0','8');

    popInplace('2','3');
    popInplace('3','5');

    popInplace('0','6');
    popInplace('0','9');
    popInplace('0','A');
    popInplace('6','9');
    popInplace('6','A');
    popInplace('9','A');

    System.out.println("Ups: " + ups);
    System.out.println("Downs: " + downs);
    System.out.println("Inplace: " + inplace);

  }
  public void popUp(char a, char b)
  {
    if (getSticksCh(a)+1 != getSticksCh(b)) E.er();

    if (!ups.containsKey(a)) ups.put(a, new TreeSet<Character>());
    ups.get(a).add(b);

    if (!downs.containsKey(b)) downs.put(b, new TreeSet<Character>());
    downs.get(b).add(a);
  }
  public void popInplace(char a, char b)
  {
    if (!inplace.containsKey(a)) inplace.put(a, new TreeSet<Character>());
    if (!inplace.containsKey(b)) inplace.put(b, new TreeSet<Character>());

    inplace.get(a).add(b);
    inplace.get(b).add(a);

  }


  Random rnd=new Random();

  public class Matho
  {
    List<String> tokens;
    String line;
    public Matho(String line)
    {
      this.line = line;
      tokens = Tok.smart(line);
    }

    public int getSticks()
    {
      int sum =0;
      for(int i=0; i<line.length(); i++)
      {
        char z = line.charAt(i);
        sum += getSticksCh(z);
      }
      return sum;
    }
   public boolean isTrueP1()
    {
      int left=0;
      int right=0;
      int a = Integer.parseInt(tokens.get(0),11);
      int b = Integer.parseInt(tokens.get(2),11);
      int c = Integer.parseInt(tokens.get(4),11);
      int d = Integer.parseInt(tokens.get(6),11);
      if (tokens.get(1).equals("+")) left = a+b;
      if (tokens.get(1).equals("-")) left = a-b;

      if (tokens.get(5).equals("+")) right = c+d;
      if (tokens.get(5).equals("-")) right = c-d;

      return (right==left);

    }


  }
    public int getSticksCh(char z)
    {
      Map<Character, Integer> m = new TreeMap<>();
      m.put(' ',0);
      m.put('+',2);
      m.put('-',1);
      m.put('=',2);

      m.put('1',2);
      m.put('7',3);
      m.put('4',4);
      m.put('2',5);
      m.put('3',5);
      m.put('5',5);
      m.put('0',6);
      m.put('6',6);
      m.put('9',6);
      m.put('A',6);
      m.put('8',7);

      if (!m.containsKey(z)) E.er(""+z);
      return m.get(z);
    }
 
  public String Part1(Scanner scan)
  {
    int sum = 0;

    for(String line : In.lines(scan))
    { 
      Matho m = new Matho(line);
      if (m.isTrueP1())
      {
        sum += m.getSticks();
      }

    }

    return "" + Integer.toString(sum, 11);
  }

  public String Part2(Scanner scan)
  {
    return Part1(scan);
  }
  public String Part3(Scanner scan)
  {
    popTrans();
    int sum =0;

    for(String line : In.lines(scan))
    { 
      Matho m = new Matho(line);
      if (m.isTrueP1())
      {
        sum += m.getSticks();
      }
      else
      {
        m = tryFix(line);
        if (m != null)
        {
          System.out.println("Line: {" + line +"} corrected to {" + m.line +"}");
          sum+= m.getSticks();
        }
        else
        { 
          System.out.println("Not {" + line + "}");
        }
      }
    }

    return "" + Integer.toString(sum, 11);
  }

  public Matho tryFix(String line)
  {
    for(int i=0; i<line.length(); i++)
    {
      char z = line.charAt(i);
      if (inplace.containsKey(z))
      {
        for(char n : inplace.get(z))
        {
          String l2 = replace(line, i, n);
          if (checkLine(l2)) return new Matho(l2);
        }
      }
    }
    for(int i=0; i<line.length(); i++)
    {
      char z = line.charAt(i);
      if (downs.containsKey(z))
      {
        for(char n : downs.get(z))
        {
          String l2 = replace(line, i, n);

          for(int j=0; j<line.length(); j++)
          if (i != j)
          {
            char z2 = line.charAt(j);
            if (ups.containsKey(z2))
            {
              for(char n2 : ups.get(z2))
              {
                String l3 = replace(l2, j, n2);
                if (checkLine(l3)) return new Matho(l3);
              }

            }

          }
        }

      }

    }

    return null;
    


  }

  public String replace(String in, int idx, char n)
  {
    String out = in.substring(0, idx) + n + in.substring(idx+1);
    //System.out.println(in + " // " + idx + " " + n + " // " + out);

    if (in.length() != out.length()) E.er();
    if (out.charAt(idx) != n) E.er();
    return out;

  }

  public boolean checkLine(String line)
  {
    Matho m = new Matho(line);

    if (m.isTrueP1()) return true;

    return false;
  }
}
