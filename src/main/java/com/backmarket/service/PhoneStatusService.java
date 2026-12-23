package com.backmarket.service;

import com.backmarket.dto.PagedResult;
import com.backmarket.entity.PhoneStatus;
import com.backmarket.repository.PhoneStatusRepository;
import com.backmarket.util.Pagination;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PhoneStatusService {

    @Autowired
    private PhoneStatusRepository phoneStatusRepository;

    public PagedResult<PhoneStatus> getStatuses(String search, Integer limit, Integer page) {
        String term = search == null ? "" : search.trim().toLowerCase();
        List<PhoneStatus> filtered = phoneStatusRepository.findAll(Sort.by("order", "id")).stream()
                .filter(s -> term.isEmpty()
                        || (s.getEstado() != null && s.getEstado().toLowerCase().contains(term)))
                .toList();
        return Pagination.apply(filtered, limit, page);
    }

    public Optional<PhoneStatus> getStatusById(int id) {
        return phoneStatusRepository.findById(id);
    }

}
