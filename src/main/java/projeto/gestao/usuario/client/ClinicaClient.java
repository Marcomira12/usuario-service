package projeto.gestao.usuario.client;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import projeto.gestao.usuario.usuario.dto.ClinicaResponse;
import projeto.gestao.usuario.usuario.dto.SetorResponse;

@Component
public class ClinicaClient {

	private final RestClient restClient;

	public ClinicaClient(@LoadBalanced RestClient.Builder builder) {

		this.restClient = builder.clone().baseUrl("http://clinica").build();
	}

	public ClinicaResponse buscarClinica(Long id) {

		return restClient.get().uri("/api/clinicas/{id}", id).retrieve().body(ClinicaResponse.class);
	}

	public SetorResponse buscarSetor(Long id) {

		return restClient.get().uri("/api/setores/{id}", id).retrieve().body(SetorResponse.class);
	}
}