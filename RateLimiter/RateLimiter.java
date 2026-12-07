import java.util.Map;
import java.util.HashMap;

public class RateLimiter{
	private Map<String,Service> services=new HashMap<>();

	public void registerService(Service service){
		services.put(service.serviceId,service);
	}

	public RequestDecision checkRequest(String userId,String serviceId){
		Service service=services.get(serviceId);
		if(services==null) return RequestDecision.REJECTED;
		return service.alg.allowRequest(userId,serviceId);
	}
}
