package recruitment.dev.workflowservice.delegate;

import org.flowable.engine.delegate.DelegateExecution;
import org.junit.jupiter.api.Test;
import recruitment.dev.workflowservice.TestDelegateExecutionFactory;
import recruitment.dev.workflowservice.client.CandidateClient;
import recruitment.dev.workflowservice.client.EmployeeClient;
import recruitment.dev.workflowservice.dto.candidate.CandidateResponse;
import recruitment.dev.workflowservice.dto.employee.CreateEmployeeRequest;
import recruitment.dev.workflowservice.dto.employee.EmployeeResponse;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConvertCandidateDelegateTest {

    @Test
    void createsAnActiveEmployeeAfterManagerAcceptance() {
        CandidateClient candidateClient = candidateId -> new CandidateResponse(
                candidateId, "kc-2", "Amina", "Ben Salah", "amina@example.com", "+21698765432", "Tunis"
        );
        RecordingEmployeeClient employeeClient = new RecordingEmployeeClient();
        ConvertCandidateDelegate delegate = new ConvertCandidateDelegate(candidateClient, employeeClient);
        DelegateExecution execution = TestDelegateExecutionFactory.create(Map.of(
                "candidateId", 2L,
                "position", "Ingénieure DevOps",
                "departmentId", 3L,
                "employeeRoleId", 6L
        ));

        delegate.execute(execution);

        assertTrue(employeeClient.lastRequest.active());
        assertEquals(3L, employeeClient.lastRequest.departmentId());
        assertEquals(6L, employeeClient.lastRequest.roleId());
        assertEquals(true, execution.getVariable("employeeCreated"));
    }

    private static final class RecordingEmployeeClient implements EmployeeClient {
        private CreateEmployeeRequest lastRequest;

        @Override
        public EmployeeResponse createEmployee(CreateEmployeeRequest request) {
            this.lastRequest = request;
            return new EmployeeResponse(15L, request.keycloakId(), request.firstName(), request.lastName(), request.email(), request.position());
        }
    }
}
