public class FixedWindow implements Algorithm{
	private SharedStateStore store;
	private int requestLimit;

	public FixedWindow(SharedStateStore store,int requestLimit){
		this.store=store;
		this.requestLimit=requestLimit;
	}

	@Override
	public synchronized RequestDecision allowRequest(String userId,String serviceId){
		String key=userId+":"+serviceId;
		int cnt=store.getCount(key);
		if(cnt>=requestLimit){
			return RequestDecision.REJECTED;
		}
		store.increment(key);
		return RequestDecision.ALLOWED;
	}
}
