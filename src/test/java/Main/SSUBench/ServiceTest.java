package Main.SSUBench;

import Main.SSUBench.dto.BidDTO;
import Main.SSUBench.dto.PaymentDTO;
import Main.SSUBench.dto.TaskDTO;
import Main.SSUBench.entity.Bid;
import Main.SSUBench.entity.Payment;
import Main.SSUBench.entity.Task;
import Main.SSUBench.repository.BidRepository;
import Main.SSUBench.repository.TaskRepository;
import Main.SSUBench.security.jwt.JwtContextDetails;
import Main.SSUBench.service.BidService;
import Main.SSUBench.service.PaymentService;
import Main.SSUBench.service.TaskService;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.OffsetDateTime;
import java.util.Optional;

import static net.bytebuddy.matcher.ElementMatchers.any;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.Mockito.*;

@SpringBootTest
@AutoConfigureMockMvc
public class ServiceTest {

    @MockitoBean
    TaskRepository taskRepository;

    @MockitoBean
    BidRepository bidRepository;

    @MockitoBean
    PaymentService paymentService;

    @Autowired
    @InjectMocks
    BidService bidService;

    @Autowired
    @InjectMocks
    TaskService taskService;



    @Test
    void shouldCreateBidSuccessfully() {
        when(bidRepository.findAcceptedBidByTaskId(1L)).thenReturn( Optional.empty());
        when(bidRepository.save(org.mockito.ArgumentMatchers.<Bid>any())).thenAnswer(returnsFirstArg());
        OffsetDateTime now = OffsetDateTime.now();
        BidDTO bidDTO = new BidDTO(1L,1L,2L,3L, now ,true);
        BidDTO bbidDTO = bidService.create(bidDTO);
        assertThat(bbidDTO).isNotNull();
        assertThat(bbidDTO.getAccepted()).isEqualTo(false);
        assertThat(bbidDTO.getTask_id()).isEqualTo(1L);
        assertThat(bbidDTO.getCustomer_id()).isEqualTo(2L);
        assertThat(bbidDTO.getExecutor_id()).isEqualTo(3L);



    }

    @Test
    void shouldCreatePaymentAfterComplete() {
        Task task = new Task();
        task.setId(1L);
        task.setTitle("Computer refresh");
        task.setStatus("done");
        task.setCreator_id(1L);
        task.setDescription("Install new RTX 10001000");
        task.setPrice(10000.1);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        Bid bid = new Bid();
        bid.setAccepted(true);
        bid.setTask_id(1L);
        bid.setCustomer_id(1L);
        bid.setExecutor_id(2L);
        bid.setAccepted(true);
        bid.setCreatedAt(OffsetDateTime.now());
        when(bidRepository.findAcceptedBidByTaskId(1L)).thenReturn( Optional.of(bid));
        when(paymentService.create(org.mockito.ArgumentMatchers.<PaymentDTO>any(),org.mockito.ArgumentMatchers.<JwtContextDetails>any())).thenAnswer(returnsFirstArg());
        Claims mockClaims = mock(Claims.class);
        when(mockClaims.get("id", Long.class)).thenReturn(1L);
        when(mockClaims.get("role", String.class)).thenReturn("CUSTOMER");
        when(mockClaims.getSubject()).thenReturn("ivan");
        JwtContextDetails mockUser = new JwtContextDetails(
                "mock-jwt-token",
                mockClaims
        );
        TaskDTO ttask = taskService.updateStatusToCompleted(1L, mockUser);
        assertThat(ttask.getStatus()).isEqualTo("completed");
        verify(paymentService).create(org.mockito.ArgumentMatchers.<PaymentDTO>any(),org.mockito.ArgumentMatchers.<JwtContextDetails>any());
    }

    @Test
    void shouldNotPayForNotAcceptedTask() {
        Task task = new Task();
        task.setId(1L);
        task.setTitle("Computer refresh");
        task.setStatus("done");
        task.setCreator_id(1L);
        task.setDescription("Install new RTX 10001000");
        task.setPrice(10000.1);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        Bid bid = new Bid();
        bid.setAccepted(true);
        bid.setTask_id(1L);
        bid.setCustomer_id(1L);
        bid.setExecutor_id(2L);
        bid.setAccepted(true);
        bid.setCreatedAt(OffsetDateTime.now());
        when(bidRepository.findAcceptedBidByTaskId(1L)).thenReturn( Optional.empty());
        when(paymentService.create(org.mockito.ArgumentMatchers.<PaymentDTO>any(),org.mockito.ArgumentMatchers.<JwtContextDetails>any())).thenAnswer(returnsFirstArg());
        Claims mockClaims = mock(Claims.class);
        when(mockClaims.get("id", Long.class)).thenReturn(1L);
        when(mockClaims.get("role", String.class)).thenReturn("CUSTOMER");
        when(mockClaims.getSubject()).thenReturn("ivan");
        JwtContextDetails mockUser = new JwtContextDetails(
                "mock-jwt-token",
                mockClaims
        );
        try {
            TaskDTO ttask = taskService.updateStatusToCompleted(1L, mockUser);
        }
        catch (Exception e)
        {
            assertThat(e.getMessage()).isEqualTo("Accepted Bid не найден");
        }

    }
    @Test
    void shouldNotCompleteAlreadyCompleted() {
        Task task = new Task();
        task.setId(1L);
        task.setTitle("Computer refresh");
        task.setStatus("completed");
        task.setCreator_id(1L);
        task.setDescription("Install new RTX 10001000");
        task.setPrice(10000.1);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        Bid bid = new Bid();
        bid.setAccepted(true);
        bid.setTask_id(1L);
        bid.setCustomer_id(1L);
        bid.setExecutor_id(2L);
        bid.setAccepted(true);
        bid.setCreatedAt(OffsetDateTime.now());
        when(bidRepository.findAcceptedBidByTaskId(1L)).thenReturn( Optional.empty());
        when(paymentService.create(org.mockito.ArgumentMatchers.<PaymentDTO>any(),org.mockito.ArgumentMatchers.<JwtContextDetails>any())).thenAnswer(returnsFirstArg());
        Claims mockClaims = mock(Claims.class);
        when(mockClaims.get("id", Long.class)).thenReturn(1L);
        when(mockClaims.get("role", String.class)).thenReturn("CUSTOMER");
        when(mockClaims.getSubject()).thenReturn("ivan");
        JwtContextDetails mockUser = new JwtContextDetails(
                "mock-jwt-token",
                mockClaims
        );
        try {
            TaskDTO ttask = taskService.updateStatusToCompleted(1L, mockUser);
        }
        catch (Exception e)
        {
            assertThat(e.getMessage()).isEqualTo("Нельзя завершить уже завершенную задачу");
        }

    }

    @Test
    void shouldNotGiveCreateBid() {
        Bid bid = new Bid();
        bid.setAccepted(true);
        bid.setTask_id(1L);
        bid.setCustomer_id(1L);
        bid.setExecutor_id(2L);
        when(bidRepository.findAcceptedBidByTaskId(1L)).thenReturn(Optional.of(bid));
        BidDTO bid2 = new BidDTO(3L,1L,1L,3L,OffsetDateTime.now(),false);

        try{
            bidService.create(bid2);
        }
        catch (Exception e)
        {
            assertThat(e.getMessage()).isEqualTo("Нельзя назначить исполнителя заявке, у которой уже есть исполнитель");
        }


    }

}


