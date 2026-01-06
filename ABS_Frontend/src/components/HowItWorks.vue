<template>
  <div class="hiw-page">
    <header class="hiw-header">
      <h2>How ABS appointment booking works</h2>
      <a class="btn secondary" @click.prevent="goBack">Back</a>
    </header>

    <div class="hiw-body">
      <ol>
        <li><strong>Create an account</strong> — register once so we can securely identify you.</li>
        <li><strong>Find a branch</strong> — search by suburb or branch name on the home page.</li>
        <li><strong>Choose a timeslot</strong> — pick an available slot for the service you need.</li>
        <li><strong>Book</strong> — confirm the booking; the appointment is associated with your account.</li>
        <li><strong>Check your email</strong> — booking confirmation and instructions will be sent to your email.</li>
      </ol>

      <h3>Business rules</h3>
      <ul>
        <li>Required fields: First name, Last name, Email, Phone, National ID, Password.</li>
        <li>Email and phone must be unique.</li>
        <li>National ID is validated and used to pre-fill Date of Birth where possible.</li>
        <li>Users must be at least 18 years old and DOB must not be in the future.</li>
        <li>Passwords must be at least 6 characters.</li>
      </ul>

      <h3>Tips for a smooth visit</h3>
      <ul>
        <li>Bring your ID and any supporting documents.</li>
        <li>Arrive 5–10 minutes early.</li>
        <li>If you need to reschedule, use the appointments page or contact the branch.</li>
      </ul>

      <h3>Cancel a timeslot</h3>
      <p>
        If you need to cancel a booked timeslot please do so at least one hour before the scheduled start time.
        To cancel, send an email to <strong>ABS@Capitecbank.co.za</strong> and include the branch name, date and time of the timeslot you wish to cancel and any booking reference if available.
        Cancellations requested less than one hour before the start time may not be accepted.
      </p>
    </div>
  </div>
</template>

<script setup lang="ts">
function goBack() {
  // navigate back to landing (hash route)
  if (window.location.hash) window.location.hash = ''
  else window.history.back()
}
</script>

<style scoped>
.hiw-page{padding:28px;max-width:900px;margin:32px auto}
.hiw-header{display:flex;align-items:center;justify-content:space-between}
.hiw-body{margin-top:12px}
.btn.secondary{border:1px solid #ddd;padding:8px 12px;border-radius:8px;text-decoration:none}
</style>
