package projeto.gestao.usuario.usuario.entitys;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
@SuperBuilder
@Getter
@Setter
@NoArgsConstructor
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public class Usuario {
@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idUsuario;

    private String nomeUsuario;

    private String cpfUsuario;

    private String emailUsuario;

    private String telefoneUsuario;

    private String funcaoUsuario;

    private LocalDate dataCadastroUsuario;
    @Builder.Default
    private Boolean statusUsuario=true;
   

    @Column(name = "id_setor")
    private Long idSetor;

    @Column(name = "id_clinica", nullable = false)
    private Long idClinica;
    
    private String senhaArmazenada;
    
  
}

