<script setup>
import { useAdminService } from "~/services/admin";
import { useToast } from "~/composables/useToast";

definePageMeta({
  layout: "admin",
  middleware: "admin",
});

const route = useRoute();
const router = useRouter();
const adminService = useAdminService();
const toast = useToast();

// State
const user = ref(null);
const activity = ref([]);
const isLoading = ref(true);
const isEditing = ref(false);
const isSaving = ref(false);
const isDeleting = ref(false);
const showDeleteModal = ref(false);

// Form data
const form = reactive({
  name: "",
  email: "",
  role: "",
});

// Errors
const errors = reactive({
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

// Fetch user data
const fetchUser = async () => {
  isLoading.value = true;
  try {
    const [userData, activityResponse] = await Promise.all([
      adminService.getUser(route.params.username),
      adminService
        .getUserActivity(route.params.username)
        .catch(() => ({ data: [] })),
    ]);

    user.value = userData;
    // Handle both array and paginated response formats
    activity.value = Array.isArray(activityResponse)
      ? activityResponse
      : activityResponse.data || [];

    // Populate form
    form.name = userData.name || "";
    form.email = userData.email || "";
    form.role = userData.role || "Collaborator";
  } catch (error) {
    console.error("Failed to fetch user:", error);
    toast.error("Failed to load user data");
    router.push("/admin/users");
  } finally {
    isLoading.value = false;
  }
};

// Start editing
const startEditing = () => {
  form.name = user.value?.name || "";
  form.email = user.value?.email || "";
  form.role = user.value?.role || "Collaborator";
  Object.keys(errors).forEach((key) => (errors[key] = ""));
  isEditing.value = true;
};

// Cancel editing
const cancelEditing = () => {
  isEditing.value = false;
  Object.keys(errors).forEach((key) => (errors[key] = ""));
};

// Validate form
const validateForm = () => {
  let isValid = true;
  Object.keys(errors).forEach((key) => (errors[key] = ""));

  if (!form.name.trim()) {
    errors.name = "Name is required";
    isValid = false;
  }

  if (!form.email.trim()) {
    errors.email = "Email is required";
    isValid = false;
  } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)) {
    errors.email = "Invalid email format";
    isValid = false;
  }

  if (!form.role) {
    errors.role = "Role is required";
    isValid = false;
  }

  return isValid;
};

// Save changes
const saveChanges = async () => {
  if (!validateForm()) return;

  isSaving.value = true;
  try {
    await adminService.updateUser(route.params.username, {
      name: form.name,
      email: form.email,
      role: form.role,
    });

    // Update local data
    user.value = {
      ...user.value,
      name: form.name,
      email: form.email,
      role: form.role,
    };

    isEditing.value = false;
    toast.success("User updated successfully");
  } catch (error) {
    console.error("Failed to update user:", error);
    toast.error(error.message || "Failed to update user");
  } finally {
    isSaving.value = false;
  }
};

// Toggle user status
const toggleStatus = async () => {
  try {
    if (user.value.active !== false) {
      await adminService.deactivateUser(route.params.username);
      user.value.active = false;
      toast.success("User deactivated");
    } else {
      await adminService.activateUser(route.params.username);
      user.value.active = true;
      toast.success("User activated");
    }
  } catch (error) {
    console.error("Failed to toggle status:", error);
    toast.error("Failed to update user status");
  }
};

// Delete user
const deleteUser = async () => {
  isDeleting.value = true;
  try {
    await adminService.deleteUser(route.params.username);
    toast.success("User deleted successfully");
    router.push("/admin/users");
  } catch (error) {
    console.error("Failed to delete user:", error);
    toast.error(error.message || "Failed to delete user");
    showDeleteModal.value = false;
  } finally {
    isDeleting.value = false;
  }
};

// Get role badge class
const getRoleBadgeClass = (role) => {
  const classes = {
    Administrator: "badge-primary",
    Responsible: "badge-warning",
    Collaborator: "badge-default",
  };
  return classes[role] || "badge-default";
};

// Format action
const formatAction = (action) => {
  const actions = {
    // Publication activity (user's own actions)
    UPLOAD_PUBLICATION: "Uploaded publication",
    DOWNLOAD_PUBLICATION: "Downloaded publication",
    CREATE_COMMENT: "Added comment",
    UPDATE_COMMENT: "Updated comment",
    DELETE_COMMENT: "Deleted comment",
    CREATE_RATING: "Rated publication",
    UPDATE_RATING: "Updated rating",
    DELETE_RATING: "Removed rating",
    UPDATE_VISIBILITY: "Changed visibility",
    ADD_TAG: "Added tag",
    REMOVE_TAG: "Removed tag",
    AI_SUMMARY_GENERATED: "Generated AI summary",
    AI_SUMMARY_EDITED: "Edited AI summary",
    // Admin actions (actions performed on user)
    USER_CREATED: "Account created",
    USER_UPDATED: "Account updated",
    USER_DELETED: "Account deleted",
    USER_ACTIVATED: "Account activated",
    USER_DEACTIVATED: "Account deactivated",
    USER_ROLE_CHANGED: "Role changed",
  };
  return actions[action] || action;
};

// Initialize
onMounted(() => {
  fetchUser();
});
</script>

<template>
  <div>
    <LayoutPageHeader
      :title="user?.name || route.params.username"
      subtitle="User details and management"
    >
      <template #actions>
        <NuxtLink to="/admin/users" class="btn-secondary no-underline">
          <svg
            class="w-5 h-5"
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
          >
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              stroke-width="2"
              d="M15 19l-7-7 7-7"
            />
          </svg>
          Back to Users
        </NuxtLink>
      </template>
    </LayoutPageHeader>

    <!-- Loading -->
    <div v-if="isLoading" class="flex justify-center py-16">
      <UiSpinner size="lg" />
    </div>

    <template v-else-if="user">
      <div class="grid grid-cols-1 lg:grid-cols-3 gap-8">
        <!-- User Info Card -->
        <div class="lg:col-span-1">
          <div class="card text-center">
            <UiAvatar
              :name="user.name || user.username"
              size="xl"
              class="mx-auto mb-4"
            />

            <h2 class="text-xl font-mono font-bold uppercase">
              {{ user.name || user.username }}
            </h2>

            <p class="text-concrete-600 mt-1">@{{ user.username }}</p>

            <div class="flex items-center justify-center gap-2 mt-4">
              <span :class="getRoleBadgeClass(user.role)">
                {{ user.role }}
              </span>
              <span
                :class="
                  user.active !== false ? 'badge-success' : 'badge-danger'
                "
              >
                {{ user.active !== false ? "Active" : "Inactive" }}
              </span>
            </div>

            <div class="divider"></div>

            <div class="text-left space-y-3">
              <div>
                <span class="form-label text-xs">Email</span>
                <p class="text-concrete-700">{{ user.email || "Not set" }}</p>
              </div>

              <div v-if="user.createdAt">
                <span class="form-label text-xs">Created</span>
                <p class="text-concrete-700">
                  {{ new Date(user.createdAt).toLocaleDateString() }}
                </p>
              </div>

              <div v-if="user.lastLogin">
                <span class="form-label text-xs">Last Login</span>
                <p class="text-concrete-700">
                  {{ new Date(user.lastLogin).toLocaleString() }}
                </p>
              </div>
            </div>

            <div class="divider"></div>

            <!-- Quick Actions -->
            <div class="space-y-2">
              <UiButton
                variant="secondary"
                size="sm"
                class="w-full"
                @click="toggleStatus"
              >
                <svg
                  v-if="user.active !== false"
                  class="w-4 h-4"
                  fill="none"
                  stroke="currentColor"
                  viewBox="0 0 24 24"
                >
                  <path
                    stroke-linecap="round"
                    stroke-linejoin="round"
                    stroke-width="2"
                    d="M18.364 18.364A9 9 0 005.636 5.636m12.728 12.728A9 9 0 015.636 5.636m12.728 12.728L5.636 5.636"
                  />
                </svg>
                <svg
                  v-else
                  class="w-4 h-4"
                  fill="none"
                  stroke="currentColor"
                  viewBox="0 0 24 24"
                >
                  <path
                    stroke-linecap="round"
                    stroke-linejoin="round"
                    stroke-width="2"
                    d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"
                  />
                </svg>
                {{ user.active !== false ? "Deactivate" : "Activate" }}
              </UiButton>

              <UiButton
                variant="danger"
                size="sm"
                class="w-full"
                @click="showDeleteModal = true"
              >
                <svg
                  class="w-4 h-4"
                  fill="none"
                  stroke="currentColor"
                  viewBox="0 0 24 24"
                >
                  <path
                    stroke-linecap="round"
                    stroke-linejoin="round"
                    stroke-width="2"
                    d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"
                  />
                </svg>
                Delete User
              </UiButton>
            </div>
          </div>
        </div>

        <!-- Edit Form & Activity -->
        <div class="lg:col-span-2 space-y-6">
          <!-- Edit Form -->
          <div class="card">
            <div class="flex items-center justify-between mb-6">
              <h3 class="font-mono text-lg font-bold uppercase">
                Account Information
              </h3>

              <UiButton
                v-if="!isEditing"
                variant="secondary"
                size="sm"
                @click="startEditing"
              >
                <svg
                  class="w-4 h-4"
                  fill="none"
                  stroke="currentColor"
                  viewBox="0 0 24 24"
                >
                  <path
                    stroke-linecap="round"
                    stroke-linejoin="round"
                    stroke-width="2"
                    d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"
                  />
                </svg>
                Edit
              </UiButton>
            </div>

            <form @submit.prevent="saveChanges" class="space-y-6">
              <!-- Username (readonly) -->
              <div class="form-group">
                <label class="form-label">Username</label>
                <UiInput
                  :model-value="user.username"
                  disabled
                  class="bg-concrete-200"
                />
                <p class="form-hint">Username cannot be changed</p>
              </div>

              <!-- Name -->
              <div class="form-group">
                <label class="form-label">Full Name</label>
                <UiInput
                  v-if="isEditing"
                  v-model="form.name"
                  type="text"
                  placeholder="Enter full name"
                  :error="errors.name"
                />
                <p v-else class="text-concrete-700 py-3">
                  {{ user.name || "Not set" }}
                </p>
                <p v-if="errors.name" class="form-error">{{ errors.name }}</p>
              </div>

              <!-- Email -->
              <div class="form-group">
                <label class="form-label">Email</label>
                <UiInput
                  v-if="isEditing"
                  v-model="form.email"
                  type="email"
                  placeholder="Enter email"
                  :error="errors.email"
                />
                <p v-else class="text-concrete-700 py-3">
                  {{ user.email || "Not set" }}
                </p>
                <p v-if="errors.email" class="form-error">{{ errors.email }}</p>
              </div>

              <!-- Role -->
              <div class="form-group">
                <label class="form-label">Role</label>
                <UiSelect
                  v-if="isEditing"
                  v-model="form.role"
                  :options="roleOptions"
                  :error="errors.role"
                />
                <p v-else class="py-3">
                  <span :class="getRoleBadgeClass(user.role)">
                    {{ user.role }}
                  </span>
                </p>
                <p v-if="errors.role" class="form-error">{{ errors.role }}</p>
              </div>

              <!-- Actions -->
              <div
                v-if="isEditing"
                class="flex items-center gap-4 pt-4 border-t-2 border-concrete-300"
              >
                <UiButton type="submit" :loading="isSaving">
                  Save Changes
                </UiButton>
                <UiButton
                  type="button"
                  variant="secondary"
                  @click="cancelEditing"
                  :disabled="isSaving"
                >
                  Cancel
                </UiButton>
              </div>
            </form>
          </div>

          <!-- User Activity -->
          <div class="card">
            <h3 class="font-mono text-lg font-bold uppercase mb-4">
              Recent Activity
            </h3>

            <div v-if="activity.length" class="space-y-3">
              <div
                v-for="(item, index) in activity.slice(0, 10)"
                :key="index"
                class="flex items-start gap-3 p-3 bg-concrete-100"
              >
                <div
                  class="w-8 h-8 bg-concrete-200 flex items-center justify-center flex-shrink-0"
                >
                  <svg
                    class="w-4 h-4 text-concrete-600"
                    fill="none"
                    stroke="currentColor"
                    viewBox="0 0 24 24"
                  >
                    <path
                      stroke-linecap="round"
                      stroke-linejoin="round"
                      stroke-width="2"
                      d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"
                    />
                  </svg>
                </div>
                <div class="flex-1">
                  <p class="text-sm font-medium text-concrete-900">
                    {{ formatAction(item.action) }}
                  </p>
                  <p v-if="item.details" class="text-xs text-concrete-600 mt-1">
                    {{ item.details }}
                  </p>
                  <p class="text-xs text-concrete-500 mt-1">
                    {{ new Date(item.timestamp).toLocaleString() }}
                  </p>
                </div>
              </div>
            </div>

            <div v-else class="text-center py-8">
              <svg
                class="w-12 h-12 mx-auto text-concrete-400 mb-2"
                fill="none"
                stroke="currentColor"
                viewBox="0 0 24 24"
              >
                <path
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  stroke-width="2"
                  d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"
                />
              </svg>
              <p class="text-sm text-concrete-600">No activity recorded</p>
            </div>
          </div>
        </div>
      </div>
    </template>

    <!-- Delete Confirmation Modal -->
    <UiModal v-model="showDeleteModal" title="Delete User">
      <div class="space-y-4">
        <div class="alert-danger">
          <p class="font-bold">Warning!</p>
          <p class="mt-1">
            This action cannot be undone. The user
            <strong>{{ user?.username }}</strong> will be permanently deleted.
          </p>
        </div>

        <p class="text-concrete-700">
          Are you sure you want to delete this user? All their data will be
          lost.
        </p>
      </div>

      <template #footer>
        <UiButton
          variant="secondary"
          @click="showDeleteModal = false"
          :disabled="isDeleting"
        >
          Cancel
        </UiButton>
        <UiButton variant="danger" :loading="isDeleting" @click="deleteUser">
          Delete User
        </UiButton>
      </template>
    </UiModal>
  </div>
</template>
