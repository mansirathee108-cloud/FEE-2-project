/**
 * Client-side form validation (no backend required)
 * Provides validation for login and other forms
 */

/**
 * Validate login form (username + password)
 * Returns { success: boolean, results: [{ field, valid, message }] }
 */
export async function validateForm({ username, password }) {
  // Simulate async validation for consistent API
  await new Promise(resolve => setTimeout(resolve, 100));

  const results = [];

  // Username validation
  const usernameValid = username && username.length >= 3;
  results.push({
    field: 'username',
    valid: usernameValid,
    message: usernameValid ? 'Username: OK' : 'Username: Too short (min 3 chars)',
  });

  // Password validation
  let hasUpper = false, hasLower = false, hasDigit = false;
  if (password) {
    for (const c of password) {
      if (c >= 'A' && c <= 'Z') hasUpper = true;
      if (c >= 'a' && c <= 'z') hasLower = true;
      if (c >= '0' && c <= '9') hasDigit = true;
    }
  }
  const passwordValid = hasUpper && hasLower && hasDigit && password && password.length >= 8;
  results.push({
    field: 'password',
    valid: passwordValid,
    message: passwordValid ? 'Password: OK' : 'Password: Needs upper, lower, digit, 8+ chars',
  });

  const success = results.every(r => r.valid);
  return { success, results };
}

/**
 * Validate a generic form field
 */
export function validateField(field, value, rules = {}) {
  const errors = [];

  if (rules.required && (!value || !value.trim())) {
    errors.push(`${field} is required`);
  }

  if (rules.minLength && value && value.length < rules.minLength) {
    errors.push(`${field} must be at least ${rules.minLength} characters`);
  }

  if (rules.maxLength && value && value.length > rules.maxLength) {
    errors.push(`${field} must be no more than ${rules.maxLength} characters`);
  }

  if (rules.pattern && value && !rules.pattern.test(value)) {
    errors.push(`${field} format is invalid`);
  }

  return {
    field,
    valid: errors.length === 0,
    message: errors.length === 0 ? `${field}: OK` : errors.join(', '),
  };
}

/**
 * Validate multiple fields at once
 */
export function validateFields(fields) {
  const results = Object.entries(fields).map(([field, { value, rules }]) =>
    validateField(field, value, rules)
  );

  const success = results.every(r => r.valid);
  return { success, results };
}