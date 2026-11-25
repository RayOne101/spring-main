package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.dto.ReservationResponseDTO;
import tn.esprit.autoloc.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.dto.VehiculeDTO;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.mapper.ReservationMapper;
import tn.esprit.autoloc.mapper.VehiculeMapper;
import tn.esprit.autoloc.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AffectationServiceTest {

    @Mock
    private IReservationRepository reservationRepository;
    @Mock
    private IClientRepository clientRepository;
    @Mock
    private IVehiculeRepository vehiculeRepository;
    @Mock
    private IEquipementRepository equipementRepository;
    @Mock
    private IMaintenanceRepository maintenanceRepository;
    @Mock
    private IContratRepository contratRepository;
    @Mock
    private IAgenceRepository agenceRepository;

    @Mock
    private ReservationMapper reservationMapper;
    @Mock
    private VehiculeMapper vehiculeMapper;
    @Mock
    private ContratMapper contratMapper;

    private ReservationServiceImpl reservationService;
    private VehiculeServiceImpl vehiculeService;
    private ContratServiceImpl contratService;
    private AffectationServiceImpl affectationService;

    @BeforeEach
    void setUp() {
        reservationService = new ReservationServiceImpl(
                reservationRepository,
                clientRepository,
                vehiculeRepository,
                contratRepository,
                reservationMapper
        );

        vehiculeService = new VehiculeServiceImpl(
                vehiculeRepository,
                agenceRepository,
                equipementRepository,
                maintenanceRepository,
                vehiculeMapper
        );

        contratService = new ContratServiceImpl(
                contratRepository,
                reservationRepository,
                contratMapper
        );

        affectationService = new AffectationServiceImpl(
                reservationService,
                vehiculeService,
                contratService
        );
    }

    @Test
    @DisplayName("Service 1: affecterReservationAClient - Succès")
    void testAffecterReservationAClient_Success() {
        Long reservationId = 1L;
        String nom = "Dupont";
        String prenom = "Jean";

        Reservation reservation = new Reservation();
        reservation.setIdReservation(reservationId);

        Client client = new Client();
        client.setIdClient(10L);
        client.setNom(nom);
        client.setPrenom(prenom);

        ReservationResponseDTO responseDTO = new ReservationResponseDTO();
        responseDTO.setIdReservation(reservationId);
        responseDTO.setClientId(10L);

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
        when(clientRepository.findFirstByNomAndPrenom(nom, prenom)).thenReturn(Optional.of(client));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);
        when(reservationMapper.toResponseDto(any(Reservation.class))).thenReturn(responseDTO);

        ReservationResponseDTO result = affectationService.affecterReservationAClient(reservationId, nom, prenom);

        assertNotNull(result);
        assertEquals(reservationId, result.getIdReservation());
        assertEquals(10L, result.getClientId());
        assertEquals(client, reservation.getClient());
        verify(reservationRepository).save(reservation);
    }

    @Test
    @DisplayName("Service 1: affecterReservationAClient - Client inexistant lève ResourceNotFoundException")
    void testAffecterReservationAClient_ClientNotFound() {
        Long reservationId = 1L;
        Reservation reservation = new Reservation();
        reservation.setIdReservation(reservationId);

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
        when(clientRepository.findFirstByNomAndPrenom("Inconnu", "Personne")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                affectationService.affecterReservationAClient(reservationId, "Inconnu", "Personne"));
    }

    @Test
    @DisplayName("Service 2: affecterVehiculeAEquipement - Succès")
    void testAffecterVehiculeAEquipement_Success() {
        Long vehiculeId = 2L;
        Long equipementId = 5L;

        Vehicule vehicule = new Vehicule();
        vehicule.setIdVehicule(vehiculeId);
        vehicule.setEquipements(new ArrayList<>());

        Equipement equipement = new Equipement();
        equipement.setIdEquipement(equipementId);
        equipement.setLibelle("GPS");

        VehiculeDTO vehiculeDTO = new VehiculeDTO();
        vehiculeDTO.setIdVehicule(vehiculeId);

        when(vehiculeRepository.findById(vehiculeId)).thenReturn(Optional.of(vehicule));
        when(equipementRepository.findById(equipementId)).thenReturn(Optional.of(equipement));
        when(vehiculeRepository.save(any(Vehicule.class))).thenReturn(vehicule);
        when(vehiculeMapper.toDto(any(Vehicule.class))).thenReturn(vehiculeDTO);

        VehiculeDTO result = affectationService.affecterVehiculeAEquipement(vehiculeId, equipementId);

        assertNotNull(result);
        assertEquals(vehiculeId, result.getIdVehicule());
        assertTrue(vehicule.getEquipements().contains(equipement));
        verify(vehiculeRepository).save(vehicule);
    }

    @Test
    @DisplayName("Service 3: affecterMaintenanceAvehicule - Succès")
    void testAffecterMaintenanceAvehicule_Success() {
        String immatriculation = "123-TN-456";
        String description = "Vidange moteur";

        Vehicule vehicule = new Vehicule();
        vehicule.setIdVehicule(3L);
        vehicule.setImmatriculation(immatriculation);
        vehicule.setMaintenances(new ArrayList<>());

        Maintenance maintenance = new Maintenance();
        maintenance.setDescription(description);

        VehiculeDTO vehiculeDTO = new VehiculeDTO();
        vehiculeDTO.setIdVehicule(3L);
        vehiculeDTO.setImmatriculation(immatriculation);

        when(vehiculeRepository.findByImmatriculation(immatriculation)).thenReturn(Optional.of(vehicule));
        when(maintenanceRepository.findFirstByDescription(description)).thenReturn(Optional.of(maintenance));
        when(vehiculeRepository.save(any(Vehicule.class))).thenReturn(vehicule);
        when(vehiculeMapper.toDto(any(Vehicule.class))).thenReturn(vehiculeDTO);

        VehiculeDTO result = affectationService.affecterMaintenanceAvehicule(description, immatriculation);

        assertNotNull(result);
        assertEquals(StatutVehicule.MAINTENANCE, vehicule.getStatut());
        assertEquals(vehicule, maintenance.getVehicule());
        assertTrue(vehicule.getMaintenances().contains(maintenance));
        verify(maintenanceRepository).save(maintenance);
        verify(vehiculeRepository).save(vehicule);
    }

    @Test
    @DisplayName("Service 4: affecterContratAReservation - Succès")
    void testAffecterContratAReservation_Success() {
        LocalDate dateSignature = LocalDate.now();
        LocalDate dateDebut = LocalDate.now().plusDays(1);
        LocalDate dateFin = LocalDate.now().plusDays(5);

        Vehicule vehicule = new Vehicule();
        vehicule.setTarifJournalier(BigDecimal.valueOf(100));

        Reservation reservation = new Reservation();
        reservation.setIdReservation(1L);
        reservation.setDateDebut(dateDebut);
        reservation.setDateFin(dateFin);
        reservation.setVehicule(vehicule);

        ContratDTO contratDTO = new ContratDTO();
        contratDTO.setIdContrat(1L);
        contratDTO.setDateSignature(dateSignature);

        when(reservationRepository.findFirstByDateDebutAndDateFinAndContratIsNull(dateDebut, dateFin))
                .thenReturn(Optional.of(reservation));
        when(contratRepository.save(any(Contrat.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(contratMapper.toDto(any(Contrat.class))).thenReturn(contratDTO);

        ContratDTO result = affectationService.affecterContratAReservation(dateSignature, dateDebut, dateFin);

        assertNotNull(result);
        assertEquals(dateSignature, result.getDateSignature());
        verify(contratRepository).save(any(Contrat.class));
    }

    @Test
    @DisplayName("Service 5: creerReservationEtContratAssocie - Succès")
    void testCreerReservationEtContratAssocie_Success() {
        LocalDate now = LocalDate.now();
        ReservationWithContratRequestDTO requestDTO = ReservationWithContratRequestDTO.builder()
                .clientId(1L)
                .vehiculeId(2L)
                .dateDebut(now)
                .dateFin(now.plusDays(3))
                .dateSignature(now)
                .statut(StatutReservation.CONFIRMEE)
                .montantTotal(BigDecimal.valueOf(300))
                .valide(true)
                .build();

        Client client = new Client();
        client.setIdClient(1L);

        Vehicule vehicule = new Vehicule();
        vehicule.setIdVehicule(2L);
        vehicule.setTarifJournalier(BigDecimal.valueOf(100));

        Reservation reservation = new Reservation();
        reservation.setIdReservation(10L);

        ReservationResponseDTO responseDTO = new ReservationResponseDTO();
        responseDTO.setIdReservation(10L);

        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(vehiculeRepository.findById(2L)).thenReturn(Optional.of(vehicule));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);
        when(contratRepository.save(any(Contrat.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(reservationMapper.toResponseDto(any(Reservation.class))).thenReturn(responseDTO);

        ReservationResponseDTO result = affectationService.creerReservationEtContratAssocie(requestDTO);

        assertNotNull(result);
        assertEquals(10L, result.getIdReservation());
        verify(reservationRepository).save(any(Reservation.class));
        verify(contratRepository).save(any(Contrat.class));
    }
}
