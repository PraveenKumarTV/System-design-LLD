public class Main{
	public static void main(String[] args){
		SharedStateStore store=new SharedStateStore();
		Algorithm alg=new FixedWindow(store,3);
		Service login=new Service("S1","Login",3,alg);
		RateLimiter rl=new RateLimiter();
		rl.registerService(login);
		RLClient c1=new RLClient(rl);
		RLClient c2=new RLClient(rl);

		c1.sendRequest("UserA","S1");
		c2.sendRequest("UserA","S1");
		c1.sendRequest("UserA","S1");
		c2.sendRequest("UserA","S1");
		c1.sendRequest("UserA","S1");
	}
}
