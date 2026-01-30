<script setup>
import { useAdminService } from "~/services/admin";
import { useToast } from "~/composables/useToast";

definePageMeta({
  layout: "admin",
  middleware: "admin",
});

const router = useRouter();
const adminService = useAdminService();
const toast = useToast();

// State
const isSubmitting = ref(false);

// Form data
const form = reactive({
  username: "",
  name: "",
  email: "",
  role: "Collaborator",
});

// Errors
const errors = reactive({
  username: "",
  name: "",
  email: "",
  role: "",
});

// Role options
const roleOptions = [
  { value: "Collaborator", label: "Collaborator" },
  { value: "Responsible", label: "Responsible" },
  { value: "Administrator", label: "Administrator" },
];

// Validate form
const validateForm = () => {
  let isValid = true;

  // Reset errors
  Object.keys(errors).forEach((key) => (errors[key] = ""));

  // Username
  if (!form.username.trim()) {
    errors.username = "Username is required";
    isValid = false;
  } else if (form.username.length < 3) {
    errors.username = "Username must be at least 3 characters";
    isValid = false;
  } else if (!/^[a-zA-Z0-9_]+$/.test(form.username)) {
    errors.username =
      "Username can only contain letters, numbers, and underscores";
    isValid = false;
  }

  // Name
  if (!form.name.trim()) {
    errors.name = "Name is required";
    isValid = false;
  }

  // Email
  if (!form.email.trim()) {
    errors.email = "Email is required";
    isValid = false;
  } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)) {
    errors.email = "Invalid email format";
    isValid = false;
  }

  // Role
  if (!form.role) {
    errors.role = "Role is required";
    isValid = false;
  }

  return isValid;
};

// Submit form
const handleSubmit = async () => {
  if (!validateForm()) return;

  isSubmitting.value = true;
  try {
    await adminService.createUser({
      username: form.username,
      name: form.name,
      email: form.email,
      role: form.role,
    });

    toast.success(`User ${form.username} created successfully`);
    router.push("/admin/users");
  } catch (error) {
    console.error("Failed to create user:", error);

    // Handle specific errors
    if (error.message?.includes("username")) {
      errors.username = "Username already exists";
    } else if (error.message?.includes("email")) {
      errors.email = "Email already in use";
    } else {
      toast.error(error.message || "Failed to create user");
    }
  } finally {
    isSubmitting.value = false;
  }
};
</script>

<template>
  <div>
    <LayoutPageHeader
      title="Create User"
      subtitle="Add a new user to the system"
    />

    <div class="max-w-2xl">
      <div class="card">
        <form @submit.prevent="handleSubmit" class="space-y-6">
          <!-- Username -->
          <div class="form-group">
            <label class="form-label">Username *</label>
            <UiInput
              v-model="form.username"
              type="text"
              placeholder="Enter username"
              :error="errors.username"
              autocomplete="off"
            />
            <p v-if="errors.username" class="form-error">
              {{ errors.username }}
            </p>
            <p v-else class="form-hint">
              Letters, numbers, and underscores only
            </p>
          </div>

          <!-- Name -->
          <div class="form-group">
            <label class="form-label">Full Name *</label>
            <UiInput
              v-model="form.name"
              type="text"
              placeholder="Enter full name"
              :error="errors.name"
            />
            <p v-if="errors.name" class="form-error">{{ errors.name }}</p>
          </div>

          <!-- Email -->
          <div class="form-group">
            <label class="form-label">Email *</label>
            <UiInput
              v-model="form.email"
              type="email"
              placeholder="Enter email address"
              :error="errors.email"
            />
            <p v-if="errors.email" class="form-error">{{ errors.email }}</p>
          </div>

          <!-- Role -->
          <div class="form-group">
            <label class="form-label">Role *</label>
            <UiSelect
              v-model="form.role"
              :options="roleOptions"
              placeholder="Select role"
              :error="errors.role"
            />
            <p v-if="errors.role" class="form-error">{{ errors.role }}</p>
            <p v-else class="form-hint">
              Collaborator: Basic access | Responsible: Can manage collaborators
              | Administrator: Full access
            </p>
          </div>

          <!-- Info about password -->
          <UiAlert variant="info" class="mt-4">
            A random password will be generated and sent to the user's email
            address.
          </UiAlert>

          <!-- Actions -->
          <div
            class="flex items-center gap-4 pt-4 border-t-2 border-concrete-300"
          >
            <UiButton type="submit" :loading="isSubmitting">
              Create User
            </UiButton>
            <NuxtLink to="/admin/users" class="btn-secondary no-underline">
              Cancel
            </NuxtLink>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>
