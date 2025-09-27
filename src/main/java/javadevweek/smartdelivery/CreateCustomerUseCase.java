package javadevweek.smartdelivery;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

@Service
public class CreateCustomerUseCase {

    @PersistenceContext
    private EntityManager em;

    private final RestTemplate restTemplate = new RestTemplate();

    @Transactional
    public void execute(CustomerEntity customerEntity) {

        String url = "https://viacep.com.br/ws/" + customerEntity.getZipCode() + "/json/";

        try {
            ViaCepDTO viaCepDTO = restTemplate.getForObject(url, ViaCepDTO.class);
            customerEntity.setAddress(viaCepDTO.getLogradouro());
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao consultar o CEP " + customerEntity.getZipCode());
        }

        String jpql = "SELECT count(c) FROM CustomerEntity c WHERE c.email = :email";
        Long count = em.createQuery(jpql, Long.class)
                .setParameter("email", customerEntity.getEmail())
                .getSingleResult();
        if (count > 0) {
            throw new IllegalArgumentException("Email já cadastrado");
        }
        em.persist(customerEntity);
        System.out.println(customerEntity);
    }
}
