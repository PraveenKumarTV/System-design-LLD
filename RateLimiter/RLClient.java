public class RLClient{
	private RateLimiter rateLimiter;

	public RLClient(RateLimiter rateLimiter){
		this.rateLimiter=rateLimiter;
	}

	public void sendRequest(String userId,String serviceId){
		RequestDecision decision=rateLimiter.checkRequest(userId,serviceId);
		System.out.println(userId+"->"+decision);
	}
}
