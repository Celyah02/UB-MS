package com.utility.billing.customer;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.utility.billing.common.exception.BadRequestException;
import com.utility.billing.common.exception.ResourceNotFoundException;
import com.utility.billing.customer.dto.CreateCustomerRequest;
import com.utility.billing.customer.dto.CustomerResponse;
import com.utility.billing.customer.dto.UpdateCustomerRequest;
import com.utility.billing.customer.dto.UpdateCustomerStatusRequest;
import com.utility.billing.notification.NotificationService;

/**
 * Business logic for customer management.
 * Enforces uniqueness rules on national ID, email, and phone number.
 * Inactive customers cannot receive bills.
 */
@Service
public class CustomerService {

	private final CustomerRepository customerRepository;
	private final NotificationService notificationService;

	public CustomerService(
			CustomerRepository customerRepository,
			NotificationService notificationService) {
		this.customerRepository = customerRepository;
		this.notificationService = notificationService;
	}

	/** Creates a new customer after validating uniqueness constraints. */
	@Transactional
	public CustomerResponse create(CreateCustomerRequest request) {
		if (customerRepository.existsByNationalId(request.nationalId())) {
			throw new BadRequestException("A customer with this National ID is already registered");
		}
		if (customerRepository.existsByEmail(request.email().toLowerCase())) {
			throw new BadRequestException("A customer with this email is already registered");
		}
		if (customerRepository.existsByPhoneNumber(request.phoneNumber())) {
			throw new BadRequestException("A customer with this phone number is already registered");
		}

		Customer customer = new Customer(
				request.fullNames(),
				request.nationalId(),
				request.email().toLowerCase(),
				request.phoneNumber(),
				request.address(),
				CustomerStatus.ACTIVE);

		Customer saved = customerRepository.save(customer);

		notificationService.createAndSendEmail(
				null,
				saved.getEmail(),
				saved.getFullNames(),
				"Welcome to Utility Billing System",
				"Dear " + saved.getFullNames() + ", your customer account has been successfully registered. "
						+ "You will receive utility bills at this email address.",
				com.utility.billing.notification.NotificationType.CUSTOMER_REGISTERED);

		return CustomerResponse.from(saved);
	}

	/** Returns all customers. */
	public List<CustomerResponse> findAll() {
		return customerRepository.findAll()
				.stream()
				.map(CustomerResponse::from)
				.toList();
	}

	/** Returns a single customer by ID. */
	public CustomerResponse findById(Long id) {
		return CustomerResponse.from(getCustomerOrThrow(id));
	}

	/** Updates mutable customer fields. National ID cannot be changed. */
	@Transactional
	public CustomerResponse update(Long id, UpdateCustomerRequest request) {
		Customer customer = getCustomerOrThrow(id);

		if (request.email() != null && !request.email().equalsIgnoreCase(customer.getEmail())) {
			if (customerRepository.existsByEmail(request.email().toLowerCase())) {
				throw new BadRequestException("A customer with this email is already registered");
			}
			customer.setEmail(request.email());
		}
		if (request.phoneNumber() != null && !request.phoneNumber().equals(customer.getPhoneNumber())) {
			if (customerRepository.existsByPhoneNumber(request.phoneNumber())) {
				throw new BadRequestException("A customer with this phone number is already registered");
			}
			customer.setPhoneNumber(request.phoneNumber());
		}
		if (request.fullNames() != null) customer.setFullNames(request.fullNames());
		if (request.address() != null) customer.setAddress(request.address());

		return CustomerResponse.from(customerRepository.save(customer));
	}

	/** Activates or deactivates a customer. */
	@Transactional
	public CustomerResponse updateStatus(Long id, UpdateCustomerStatusRequest request) {
		Customer customer = getCustomerOrThrow(id);
		customer.setStatus(request.status());
		Customer saved = customerRepository.save(customer);

		String statusMsg = request.status() == CustomerStatus.ACTIVE ? "activated" : "deactivated";
		notificationService.createAndSendEmail(
				null,
				saved.getEmail(),
				saved.getFullNames(),
				"Account Status Updated",
				"Dear " + saved.getFullNames() + ", your customer account has been " + statusMsg + ".",
				com.utility.billing.notification.NotificationType.CUSTOMER_STATUS_CHANGED);

		return CustomerResponse.from(saved);
	}

	/** Retrieves entity or throws 404. Used internally by other services. */
	public Customer getCustomerOrThrow(Long id) {
		return customerRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));
	}

	/** Validates that the customer is ACTIVE. Used before billing. */
	public void assertCustomerIsActive(Customer customer) {
		if (customer.getStatus() == CustomerStatus.INACTIVE) {
			throw new BadRequestException("Inactive customer cannot receive bills: " + customer.getFullNames());
		}
	}
}
