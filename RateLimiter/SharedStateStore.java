import java.util.HashMap;
import java.util.Map;

public class SharedStateStore{
	private Map<String,Integer> requests=new HashMap<>();
		
	//Using synchronized to avoid race condition which may caused by multiple rate limiter clients
	public synchronized int getCount(String key){
		return requests.getOrDefault(key,0);
	}

	public synchronized void increment(String key){
		requests.put(key,getCount(key)+1);
	}
}
