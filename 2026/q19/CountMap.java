import java.util.TreeMap;

public class CountMap<K, Long> extends TreeMap<K, Long>
{ 

	public long add(K k, long val)
  {
    long prev = 0L;
    if (super.containsKey(k)) prev += super.get(k);
    put(k, Long.valueOf(prev + val));

    return prev + val;
  }

}

