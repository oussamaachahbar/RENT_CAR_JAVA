package org.team.rentwheels.repositories;

import org.team.rentwheels.models.BlackList;

import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

public interface BlackListRepository {
    void addItemToBlackList(BlackList blackListItem) throws SQLException;
    void deleteItemFromBlackList(int entry_id) throws SQLException;
    void updateItemFromBlackList(int entry_id,BlackList updatedBlackListItem) throws SQLException;
    int getNbrCustomersInBlackList() throws SQLException;

    BlackList getItemFromBlackListWithId(int entry_id) throws SQLException;


    boolean checkIfCustomerExistInBlackList(int customer_id) throws SQLException;
    List<BlackList> getAllItemsInBlackList() throws SQLException;
}
