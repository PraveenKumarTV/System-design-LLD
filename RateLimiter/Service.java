public class Service{
	String serviceId;
	String name;
	int reqlim;
	Algorithm alg;

	public Service(String id,String name,int lim,Algorithm algm){
		serviceId=id;
		this.name=name;
		reqlim=lim;
		alg=algm;
	}
}
