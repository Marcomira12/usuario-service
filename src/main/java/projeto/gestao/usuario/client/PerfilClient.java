package projeto.gestao.usuario.client;

import java.util.Set;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class PerfilClient {

	private final RestClient restClient;

	public PerfilClient(@LoadBalanced RestClient.Builder builder) {

		this.restClient = builder.clone().baseUrl("http://perfil").build();
	}

	public void atribuirPerfis(Long idUsuario, Set<String> perfis) {

		restClient.put().uri("/api/perfis/usuarios/{id}", idUsuario).body(perfis).retrieve().toBodilessEntity();
	}

	public Set<String> buscarPerfis(Long idUsuario) {

		return restClient.get().uri("/api/perfis/usuarios/{id}", idUsuario).retrieve()
				.body(new ParameterizedTypeReference<Set<String>>() {
				});
	}

	public Set<Long> buscarUsuariosPorPerfil(String perfil) {

		return restClient.get().uri("/api/perfis/{perfil}/usuarios", perfil).retrieve()
				.body(new ParameterizedTypeReference<Set<Long>>() {
				});
	}
}