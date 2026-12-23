package dao.challenge;

import dao.admin.AdminDAO;
import exception.DAOException;
import model.Challenge;
import model.ChallengeTag;
import model.ConcreteChallenge;
import utility.ChallengeDecoratorManager;
import utility.ConfigManager;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

public class ChallengeDAODemo extends ChallengeDAO {

    private final Map<String, Challenge> challenges = new LinkedHashMap<>();

    //la demo parte con una sfida di esempio gia' aperta, pubblicata dall'admin di esempio
    public ChallengeDAODemo(AdminDAO adminDAO) {
        Challenge base = new ConcreteChallenge("Magic frog", "Draw a frog",
                adminDAO.getAdminByEmail(ConfigManager.getProperty("demo.admin")),
                LocalDateTime.now(ZoneId.systemDefault()).plusDays(5));

        Challenge demoChallenge = ChallengeDecoratorManager.applyDecorators(base,
                List.of(ChallengeTag.CHARACTER, ChallengeTag.LANDSCAPE));

        this.challenges.put(getUniqueId(demoChallenge), demoChallenge);
    }

    @Override
    public Challenge getChallengeFromId(String id) {
        Challenge challenge = this.challenges.get(id);

        if (challenge == null) {
            throw new DAOException("Couldn't find challenge with id: " + id);
        }

        return challenge;
    }

    @Override
    public List<Challenge> getAllChallenges() {
        return new ArrayList<>(this.challenges.values());
    }

    @Override
    public void save(Challenge c) {
        this.challenges.put(getUniqueId(c), c);
    }
}