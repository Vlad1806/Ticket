package org.hillel;

import org.hillel.config.RootConfig;
import org.hillel.enums.Station;
import org.hillel.persistence.entity.*;
import org.hillel.persistence.entity.enums.DirectionType;
import org.hillel.persistence.jpa.repository.SimpleVehicleDto;
import org.hillel.service.jpa.TicketClientJpa;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class JpaStater {

    public static void main(String[] args) {


        final ApplicationContext applicationContext = new AnnotationConfigApplicationContext(RootConfig.class);
        TicketClientJpa ticketClientJpa = applicationContext.getBean(TicketClientJpa.class);

        final List<VehicleEntity> vehicles = getVehicles(ticketClientJpa, 13);
        final List<JourneyEntity> journey = getJourney(ticketClientJpa, 13);

        ticketClientJpa.disableById(2L);
        System.err.println(ticketClientJpa.findAllVehiclesByName("Bus"));

        ticketClientJpa.listAllSimpleVehicles().forEach(SimpleVehicleDto::toStrings);

        ticketClientJpa.findAllByStationFrom("Kiev",0,2).forEach(System.out::println);



//        System.out.println(ticketClientJpa.findJourneyById(2L));
//
//        journey.stream().forEach(JpaStater::getStops);

    }


    private static List<VehicleEntity> getVehicles(TicketClientJpa ticketClientJpa, int countVehicle) {
        List<VehicleEntity> vehicleEntities = new ArrayList<>();
        for (int i = 0; i < countVehicle; i++) {
            VehicleEntity vehicle = buildVehicle("Bus_" + i, i + 10);
            vehicle = ticketClientJpa.createOrUpdateVehicle(vehicle);
            vehicleEntities.add(vehicle);
        }
        return vehicleEntities;
    }

    private static List<JourneyEntity> getJourney(TicketClientJpa ticketClientJpa, int countVehicle) {
        List<JourneyEntity> journeyEntities = new ArrayList<>();
        for (int i = 0; i < countVehicle; i++) {
            JourneyEntity journey = buildJourney(i % 2 == 0 ? Station.ODESSA.getStation() : Station.LVOV.getStation(),
                    i % 2 == 0 ? Station.KIEV.getStation() : Station.HARKOV.getStation(),
                    Instant.now().plusSeconds(100L * i), Instant.now().plusSeconds(1000L * i),
                    i % 2 == 0 ? DirectionType.TO : DirectionType.FROM, true);

            ticketClientJpa.createJourney(journey);

            JourneyEntity journey1 = buildJourney(i % 2 == 0 ? Station.KIEV.getStation() : Station.LVOV.getStation(),
                    i % 2 == 0 ? Station.KIEV.getStation() : Station.ODESSA.getStation(),
                    Instant.now().plusSeconds(100L * i), Instant.now().plusSeconds(1000L * i),
                    i % 2 == 0 ? DirectionType.TO : DirectionType.FROM, true);

            ticketClientJpa.createJourney(journey1);
            journeyEntities.add(journey);
            journeyEntities.add(journey1);
        }
        return journeyEntities;
    }

    private static void getStops(JourneyEntity journeyEntity){

        journeyEntity.addStop(buildStop(buildStopAdditionalInfo(12D, 13D, LocalDate.now(), journeyEntity.getStationFrom()),
                buildCommonInfo("Котовский_1", "Коблево2 описание")));

        journeyEntity.addStop(buildStop(buildStopAdditionalInfo(13D, 13D, LocalDate.now(), journeyEntity.getStationFrom()),
                buildCommonInfo("Белая церковь_2", "Белая церковь_2 описание")));
    }


    private static JourneyEntity buildJourney(final String stationFrom, final String stationTo,
                                              final Instant departure, final Instant arrival, DirectionType direction, boolean active) {
        final JourneyEntity journeyEntity = new JourneyEntity();
        journeyEntity.setStationFrom(stationFrom);
        journeyEntity.setStationTo(stationTo);
        journeyEntity.setDeparture(departure);
        journeyEntity.setArrival(arrival);
        journeyEntity.setDirection(direction);
        journeyEntity.setActive(active);
        return journeyEntity;
    }

    private static StopEntity buildStop(StopAdditionalInfoEntity stopAdditionalInfoEntity,
                                        final CommonInfo commonInfo) {
        final StopEntity stopEntity = new StopEntity();
        stopEntity.setCommonInfo(commonInfo);
        stopEntity.setActive(true);
        stopEntity.addStopAdditionalInfo(stopAdditionalInfoEntity);
        return stopEntity;
    }

    private static StopAdditionalInfoEntity buildStopAdditionalInfo(final Double latitude, final Double longitude,
                                                                    final LocalDate buildDate,
                                                                    final String city) {
        final StopAdditionalInfoEntity stopAdditionalInfoEntity = new StopAdditionalInfoEntity();
        stopAdditionalInfoEntity.setLatitude(latitude);
        stopAdditionalInfoEntity.setLongitude(longitude);
        stopAdditionalInfoEntity.setDateBuild(buildDate);
        stopAdditionalInfoEntity.setCity(city);
        return stopAdditionalInfoEntity;
    }

    private static List<VehicleSeatEntity> buildVehicleSeatEntity(final JourneyEntity journey,
                                                                  final VehicleEntity vehicle) {
        List<VehicleSeatEntity> list = new ArrayList<>();
        for (int i = 0; i <= vehicle.getMaxSeats() - 1; i++) {
            VehicleSeatEntity seatEntity = new VehicleSeatEntity();
            seatEntity.setJourney(journey);
            seatEntity.setVehicle(vehicle);
            seatEntity.setSeatNumber(i + 1);
            list.add(seatEntity);
        }
        return list;
    }

    private static VehicleEntity buildVehicle(final String name, int maxSeats) {
        final VehicleEntity vehicleEntity = new VehicleEntity();
        vehicleEntity.setName(name);
        vehicleEntity.setMaxSeats(maxSeats);
        return vehicleEntity;
    }

    private static CommonInfo buildCommonInfo(String name, String description) {
        CommonInfo commonInfo = new CommonInfo();
        commonInfo.setName(name);
        commonInfo.setDescription(description);
        return commonInfo;
    }
}
