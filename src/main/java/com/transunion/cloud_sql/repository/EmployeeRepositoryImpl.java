package com.transunion.cloud_sql.repository;

import com.transunion.cloud_sql.entity.Employee;
import com.transunion.cloud_sql.exception.DatabaseException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Component
public class EmployeeRepositoryImpl {

    @Autowired
    private EmployeeRepository primaryRepository;

    @Value("${database.fallback.enabled:true}")
    private boolean fallbackEnabled;
    
    // In-memory fallback storage
    private final ConcurrentHashMap<Long, Employee> fallbackStore = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    public Employee save(Employee employee) {
        try {
            log.debug("Attempting to save employee to primary database");
            return primaryRepository.save(employee);
        } catch (Exception e) {
            log.warn("Primary database save failed, attempting fallback", e);
            if (fallbackEnabled) {
                try {
                    return saveFallback(employee);
                } catch (Exception fallbackException) {
                    log.error("Fallback save also failed", fallbackException);
                    throw new DatabaseException("Failed to save employee to both primary and fallback storage", fallbackException);
                }
            }
            throw new DatabaseException("Failed to save employee to primary database", e);
        }
    }

    public List<Employee> saveAll(Iterable<Employee> entities) {
        try {
            log.debug("Attempting to save all employees to primary database");
            return primaryRepository.saveAll(entities);
        } catch (Exception e) {
            log.warn("Primary database saveAll failed, attempting fallback", e);
            if (fallbackEnabled) {
                try {
                    List<Employee> result = new ArrayList<>();
                    for (Employee entity : entities) {
                        result.add(saveFallback(entity));
                    }
                    return result;
                } catch (Exception fallbackException) {
                    log.error("Fallback saveAll also failed", fallbackException);
                    throw new DatabaseException("Failed to save employees to both primary and fallback storage", fallbackException);
                }
            }
            throw new DatabaseException("Failed to save employees to primary database", e);
        }
    }

    public Optional<Employee> findById(Long id) {
        try {
            log.debug("Attempting to fetch employee by id from primary database: {}", id);
            return primaryRepository.findById(id);
        } catch (Exception e) {
            log.warn("Primary database findById failed, attempting fallback", e);
            if (fallbackEnabled) {
                try {
                    return findByIdFallback(id);
                } catch (Exception fallbackException) {
                    log.error("Fallback findById also failed", fallbackException);
                    throw new DatabaseException("Failed to fetch employee by id from both primary and fallback storage", fallbackException);
                }
            }
            throw new DatabaseException("Failed to fetch employee by id from primary database", e);
        }
    }

    public boolean existsById(Long id) {
        try {
            log.debug("Attempting to check if employee exists in primary database: {}", id);
            return primaryRepository.existsById(id);
        } catch (Exception e) {
            log.warn("Primary database existsById failed, attempting fallback", e);
            if (fallbackEnabled) {
                try {
                    return fallbackStore.containsKey(id);
                } catch (Exception fallbackException) {
                    log.error("Fallback existsById also failed", fallbackException);
                    throw new DatabaseException("Failed to check employee existence in both primary and fallback storage", fallbackException);
                }
            }
            throw new DatabaseException("Failed to check employee existence in primary database", e);
        }
    }

    public List<Employee> findAll() {
        try {
            log.debug("Attempting to fetch all employees from primary database");
            return primaryRepository.findAll();
        } catch (Exception e) {
            log.warn("Primary database findAll failed, attempting fallback", e);
            if (fallbackEnabled) {
                try {
                    return new ArrayList<>(fallbackStore.values());
                } catch (Exception fallbackException) {
                    log.error("Fallback findAll also failed", fallbackException);
                    throw new DatabaseException("Failed to fetch employees from both primary and fallback storage", fallbackException);
                }
            }
            throw new DatabaseException("Failed to fetch employees from primary database", e);
        }
    }

    public List<Employee> findAllById(Iterable<Long> ids) {
        try {
            log.debug("Attempting to fetch employees by ids from primary database");
            return primaryRepository.findAllById(ids);
        } catch (Exception e) {
            log.warn("Primary database findAllById failed, attempting fallback", e);
            if (fallbackEnabled) {
                try {
                    List<Employee> result = new ArrayList<>();
                    for (Long id : ids) {
                        if (fallbackStore.containsKey(id)) {
                            result.add(fallbackStore.get(id));
                        }
                    }
                    return result;
                } catch (Exception fallbackException) {
                    log.error("Fallback findAllById also failed", fallbackException);
                    throw new DatabaseException("Failed to fetch employees by ids from both primary and fallback storage", fallbackException);
                }
            }
            throw new DatabaseException("Failed to fetch employees by ids from primary database", e);
        }
    }

    public long count() {
        try {
            log.debug("Attempting to count employees in primary database");
            return primaryRepository.count();
        } catch (Exception e) {
            log.warn("Primary database count failed, attempting fallback", e);
            if (fallbackEnabled) {
                try {
                    return fallbackStore.size();
                } catch (Exception fallbackException) {
                    log.error("Fallback count also failed", fallbackException);
                    throw new DatabaseException("Failed to count employees in both primary and fallback storage", fallbackException);
                }
            }
            throw new DatabaseException("Failed to count employees in primary database", e);
        }
    }

    public void deleteById(Long id) {
        try {
            log.debug("Attempting to delete employee by id from primary database: {}", id);
            primaryRepository.deleteById(id);
        } catch (Exception e) {
            log.warn("Primary database deleteById failed, attempting fallback", e);
            if (fallbackEnabled) {
                try {
                    fallbackStore.remove(id);
                } catch (Exception fallbackException) {
                    log.error("Fallback deleteById also failed", fallbackException);
                    throw new DatabaseException("Failed to delete employee by id from both primary and fallback storage", fallbackException);
                }
            }
            throw new DatabaseException("Failed to delete employee by id from primary database", e);
        }
    }

    public void delete(Employee entity) {
        try {
            log.debug("Attempting to delete employee from primary database: {}", entity.getId());
            primaryRepository.delete(entity);
        } catch (Exception e) {
            log.warn("Primary database delete failed, attempting fallback", e);
            if (fallbackEnabled) {
                try {
                    fallbackStore.remove(entity.getId());
                } catch (Exception fallbackException) {
                    log.error("Fallback delete also failed", fallbackException);
                    throw new DatabaseException("Failed to delete employee from both primary and fallback storage", fallbackException);
                }
            }
            throw new DatabaseException("Failed to delete employee from primary database", e);
        }
    }

    public void deleteAllById(Iterable<? extends Long> ids) {
        try {
            log.debug("Attempting to delete employees by ids from primary database");
            primaryRepository.deleteAllById(ids);
        } catch (Exception e) {
            log.warn("Primary database deleteAllById failed, attempting fallback", e);
            if (fallbackEnabled) {
                try {
                    for (Long id : ids) {
                        fallbackStore.remove(id);
                    }
                } catch (Exception fallbackException) {
                    log.error("Fallback deleteAllById also failed", fallbackException);
                    throw new DatabaseException("Failed to delete employees by ids from both primary and fallback storage", fallbackException);
                }
            }
            throw new DatabaseException("Failed to delete employees by ids from primary database", e);
        }
    }

    public void deleteAll(Iterable<? extends Employee> entities) {
        try {
            log.debug("Attempting to delete all employees from primary database");
            primaryRepository.deleteAll(entities);
        } catch (Exception e) {
            log.warn("Primary database deleteAll failed, attempting fallback", e);
            if (fallbackEnabled) {
                try {
                    for (Employee entity : entities) {
                        fallbackStore.remove(entity.getId());
                    }
                } catch (Exception fallbackException) {
                    log.error("Fallback deleteAll also failed", fallbackException);
                    throw new DatabaseException("Failed to delete all employees from both primary and fallback storage", fallbackException);
                }
            }
            throw new DatabaseException("Failed to delete all employees from primary database", e);
        }
    }

    public void deleteAll() {
        try {
            log.debug("Attempting to delete all employees from primary database");
            primaryRepository.deleteAll();
        } catch (Exception e) {
            log.warn("Primary database deleteAll failed, attempting fallback", e);
            if (fallbackEnabled) {
                try {
                    fallbackStore.clear();
                    idCounter.set(1);
                } catch (Exception fallbackException) {
                    log.error("Fallback deleteAll also failed", fallbackException);
                    throw new DatabaseException("Failed to delete all employees from both primary and fallback storage", fallbackException);
                }
            }
            throw new DatabaseException("Failed to delete all employees from primary database", e);
        }
    }

    public Optional<Employee> findByEmail(String email) {
        try {
            log.debug("Attempting to fetch employee by email from primary database: {}", email);
            return primaryRepository.findByEmail(email);
        } catch (Exception e) {
            log.warn("Primary database findByEmail failed, attempting fallback", e);
            if (fallbackEnabled) {
                try {
                    return findByEmailFallback(email);
                } catch (Exception fallbackException) {
                    log.error("Fallback findByEmail also failed", fallbackException);
                    throw new DatabaseException("Failed to fetch employee by email from both primary and fallback storage", fallbackException);
                }
            }
            throw new DatabaseException("Failed to fetch employee by email from primary database", e);
        }
    }

    // Fallback helper methods
    private Employee saveFallback(Employee employee) {
        if (employee.getId() == null) {
            employee.setId(idCounter.getAndIncrement());
        }
        fallbackStore.put(employee.getId(), employee);
        log.info("Employee saved to fallback storage with id: {}", employee.getId());
        return employee;
    }

    private Optional<Employee> findByIdFallback(Long id) {
        return Optional.ofNullable(fallbackStore.get(id));
    }

    private Optional<Employee> findByEmailFallback(String email) {
        return fallbackStore.values().stream()
                .filter(e -> Objects.equals(e.getEmail(), email))
                .findFirst();
    }
}
