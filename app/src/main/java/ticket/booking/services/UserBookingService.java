package ticket.booking.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ticket.booking.entities.Ticket;
import ticket.booking.entities.Train;
import ticket.booking.entities.User;
import ticket.booking.util.UserServiceUtil;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class UserBookingService {
    private User user;
    private List<User> userList;
    private ObjectMapper objectMapper = new ObjectMapper();
    private static final String USERS_PATH = "app/src/main/java/ticket/booking/localDb/users.json";

    public UserBookingService(User user1) throws IOException {
        this.user = user1;
        loadUsers();
        }

    public UserBookingService() throws IOException{
        loadUsers();
      }

      public List<User> loadUsers() throws IOException{
          File users = new File(USERS_PATH);
          return objectMapper.readValue(users, new TypeReference<List<User>>() {});
      }

    public Boolean loginUser(User user1) {
        Optional<User> foundUser = userList.stream().filter(user ->{
            return user.getName().equalsIgnoreCase(user.getName()) && UserServiceUtil.checkPassword(user.getPassword(),user1.getPassword());
        }).findFirst();
        return foundUser.isPresent();
    }
    public Boolean signUp(User user1){
        try{
            userList.add(user1);
            saveUserListToFile();
            return Boolean.TRUE;
        }catch(IOException ex){
            return Boolean.FALSE;
        }
    }
    // json s koi bi oject niklkr map krne ko bolte h deserialize krnaaa
    //object to json serialize krna
    private void saveUserListToFile()throws IOException{
        File usersFile = new File(USERS_PATH);
        objectMapper.writeValue(usersFile,userList);
    }

    public void fetchBooking(){
        user.printTickets();
    }

    public Boolean cancelBooking(String ticketId){
        for(User u: userList){
            if(u.getName().equalsIgnoreCase(user.getName())){
                List<Ticket> ticketsBooked = u.getTicketsBooked();
                if(ticketsBooked != null){
                    boolean removed = ticketsBooked.removeIf(t->t.getTicketId().equalsIgnoreCase(ticketId));

                    if(removed){
                        try {
                            saveUserListToFile();
                            System.out.println("Tickets cancelled successfully");
                            return true;
                        }
                        catch (IOException e){
                            System.out.println("Error while saving user data.");
                            return false;
                        }
                    }
                }
            }
        }
        System.out.println("Ticket not found");
        return false;
    }
    public List<Train> getTrains(){
        try{
            TrainService trainService = new TrainService();
            return trainService.searchTrains(source,destination);
        }
    }
}
