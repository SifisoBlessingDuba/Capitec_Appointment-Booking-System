import re
import os

REPO = "/Users/SifisoDuba/Documents/Peronal Projects/Capitec Appointment booking "

def remove_java_ts_comments(code):
    result = []
    i = 0
    n = len(code)
    while i < n:
        # String literal
        if code[i] == '"':
            j = i + 1
            while j < n:
                if code[j] == '\\':
                    j += 2
                    continue
                if code[j] == '"':
                    j += 1
                    break
                j += 1
            result.append(code[i:j])
            i = j
        # Char literal (Java)
        elif code[i] == "'":
            j = i + 1
            while j < n:
                if code[j] == '\\':
                    j += 2
                    continue
                if code[j] == "'":
                    j += 1
                    break
                j += 1
            result.append(code[i:j])
            i = j
        # Block comment
        elif code[i:i+2] == '/*':
            end = code.find('*/', i + 2)
            if end == -1:
                i = n
            else:
                i = end + 2
        # Single-line comment
        elif code[i:i+2] == '//':
            end = code.find('\n', i)
            if end == -1:
                i = n
            else:
                i = end  # keep the newline
        else:
            result.append(code[i])
            i += 1
    return ''.join(result)


def remove_css_comments(code):
    result = []
    i = 0
    n = len(code)
    while i < n:
        if code[i:i+2] == '/*':
            end = code.find('*/', i + 2)
            if end == -1:
                i = n
            else:
                i = end + 2
        else:
            result.append(code[i])
            i += 1
    return ''.join(result)


def remove_html_comments(code):
    return re.sub(r'<!--.*?-->', '', code, flags=re.DOTALL)


def clean_blank_lines(code):
    # Collapse 3+ consecutive blank lines to 1
    return re.sub(r'\n{3,}', '\n\n', code)


def process_vue(content):
    # Split into sections
    template_match = re.search(r'(<template>)(.*?)(</template>)', content, re.DOTALL)
    script_match = re.search(r'(<script[^>]*>)(.*?)(</script>)', content, re.DOTALL)
    style_match = re.search(r'(<style[^>]*>)(.*?)(</style>)', content, re.DOTALL)

    if template_match:
        cleaned = remove_html_comments(template_match.group(2))
        content = content[:template_match.start(2)] + cleaned + content[template_match.end(2):]

    # Re-search after modification
    script_match = re.search(r'(<script[^>]*>)(.*?)(</script>)', content, re.DOTALL)
    if script_match:
        cleaned = remove_java_ts_comments(script_match.group(2))
        content = content[:script_match.start(2)] + cleaned + content[script_match.end(2):]

    style_match = re.search(r'(<style[^>]*>)(.*?)(</style>)', content, re.DOTALL)
    if style_match:
        cleaned = remove_css_comments(style_match.group(2))
        content = content[:style_match.start(2)] + cleaned + content[style_match.end(2):]

    return content


JAVA_TS_EXTS = {'.java', '.ts'}
VUE_EXTS = {'.vue'}

files = [
    "ABS-backend/src/main/java/abs/co/za/AbsBackendApplication.java",
    "ABS-backend/src/main/java/abs/co/za/config/CorsConfig.java",
    "ABS-backend/src/main/java/abs/co/za/config/DataInitializerConfig.java",
    "ABS-backend/src/main/java/abs/co/za/config/WebCorsConfig.java",
    "ABS-backend/src/main/java/abs/co/za/controller/AppointmentController.java",
    "ABS-backend/src/main/java/abs/co/za/controller/BranchController.java",
    "ABS-backend/src/main/java/abs/co/za/controller/GlobalExceptionHandler.java",
    "ABS-backend/src/main/java/abs/co/za/controller/ServiceController.java",
    "ABS-backend/src/main/java/abs/co/za/controller/TimeSlotController.java",
    "ABS-backend/src/main/java/abs/co/za/controller/UserController.java",
    "ABS-backend/src/main/java/abs/co/za/controller/EmailController.java",
    "ABS-backend/src/main/java/abs/co/za/domain/Appointment.java",
    "ABS-backend/src/main/java/abs/co/za/domain/Branch.java",
    "ABS-backend/src/main/java/abs/co/za/domain/Service.java",
    "ABS-backend/src/main/java/abs/co/za/domain/TimeSlot.java",
    "ABS-backend/src/main/java/abs/co/za/domain/User.java",
    "ABS-backend/src/main/java/abs/co/za/domain/WorkingHour.java",
    "ABS-backend/src/main/java/abs/co/za/dto/appointmentDto/AppointmentRequestDto.java",
    "ABS-backend/src/main/java/abs/co/za/dto/appointmentDto/AppointmentResponseDto.java",
    "ABS-backend/src/main/java/abs/co/za/dto/branchDto/BranchRequestDto.java",
    "ABS-backend/src/main/java/abs/co/za/dto/branchDto/BranchResponseDto.java",
    "ABS-backend/src/main/java/abs/co/za/dto/serviceDto/ServiceRequestDto.java",
    "ABS-backend/src/main/java/abs/co/za/dto/serviceDto/ServiceResponseDto.java",
    "ABS-backend/src/main/java/abs/co/za/dto/timeSlotDto/TimeSlotRequestDto.java",
    "ABS-backend/src/main/java/abs/co/za/dto/timeSlotDto/TimeSlotResponseDto.java",
    "ABS-backend/src/main/java/abs/co/za/dto/userDto/LoginRequestDto.java",
    "ABS-backend/src/main/java/abs/co/za/dto/userDto/UserLoginRequestDto.java",
    "ABS-backend/src/main/java/abs/co/za/dto/userDto/UserRequestDto.java",
    "ABS-backend/src/main/java/abs/co/za/dto/userDto/UserResponseDto.java",
    "ABS-backend/src/main/java/abs/co/za/dto/userDto/EmailRequestDto.java",
    "ABS-backend/src/main/java/abs/co/za/factory/AppointmentFactory.java",
    "ABS-backend/src/main/java/abs/co/za/factory/BranchFactory.java",
    "ABS-backend/src/main/java/abs/co/za/factory/ServiceFactory.java",
    "ABS-backend/src/main/java/abs/co/za/factory/TimeSlotFactory.java",
    "ABS-backend/src/main/java/abs/co/za/factory/UserFactory.java",
    "ABS-backend/src/main/java/abs/co/za/repository/IAppointmentRepository.java",
    "ABS-backend/src/main/java/abs/co/za/repository/IBranchRepository.java",
    "ABS-backend/src/main/java/abs/co/za/repository/IServiceRepository.java",
    "ABS-backend/src/main/java/abs/co/za/repository/ITimeSlotRepository.java",
    "ABS-backend/src/main/java/abs/co/za/repository/IUserRepository.java",
    "ABS-backend/src/main/java/abs/co/za/security/CustomUserDetailsService.java",
    "ABS-backend/src/main/java/abs/co/za/security/JwtAuthenticationFilter.java",
    "ABS-backend/src/main/java/abs/co/za/security/JwtUtil.java",
    "ABS-backend/src/main/java/abs/co/za/security/SecurityConfig.java",
    "ABS-backend/src/main/java/abs/co/za/service/AppointmentService.java",
    "ABS-backend/src/main/java/abs/co/za/service/BranchService.java",
    "ABS-backend/src/main/java/abs/co/za/service/EmailService.java",
    "ABS-backend/src/main/java/abs/co/za/service/IAppointmentService.java",
    "ABS-backend/src/main/java/abs/co/za/service/IBranchService.java",
    "ABS-backend/src/main/java/abs/co/za/service/IServiceService.java",
    "ABS-backend/src/main/java/abs/co/za/service/ITimeSlotService.java",
    "ABS-backend/src/main/java/abs/co/za/service/IUserService.java",
    "ABS-backend/src/main/java/abs/co/za/service/ServiceService.java",
    "ABS-backend/src/main/java/abs/co/za/service/TimeSlotService.java",
    "ABS-backend/src/main/java/abs/co/za/service/UserService.java",
    "ABS-backend/src/main/java/abs/co/za/util/Helper.java",
    "ABS-backend/src/main/java/abs/co/za/util/TimeSlotGenerator.java",
    "ABS-backend/src/main/java/abs/co/za/util/WorkingHourUtil.java",
    "ABS-backend/src/test/java/abs/co/za/AbsBackendApplicationTests.java",
    "ABS-backend/src/test/java/abs/co/za/controller/AppointmentControllerTest.java",
    "ABS-backend/src/test/java/abs/co/za/controller/BranchControllerTest.java",
    "ABS-backend/src/test/java/abs/co/za/controller/ServiceControllerTest.java",
    "ABS-backend/src/test/java/abs/co/za/controller/TimeSlotControllerTest.java",
    "ABS-backend/src/test/java/abs/co/za/controller/UserControllerTest.java",
    "ABS-backend/src/test/java/abs/co/za/factory/AppointmentFactoryTest.java",
    "ABS-backend/src/test/java/abs/co/za/factory/BranchFactoryTest.java",
    "ABS-backend/src/test/java/abs/co/za/factory/ServiceFactoryTest.java",
    "ABS-backend/src/test/java/abs/co/za/factory/TimeSlotFactoryTest.java",
    "ABS-backend/src/test/java/abs/co/za/factory/UserFactoryTest.java",
    "ABS-backend/src/test/java/abs/co/za/service/AppointmentServiceTest.java",
    "ABS-backend/src/test/java/abs/co/za/service/BranchServiceTest.java",
    "ABS-backend/src/test/java/abs/co/za/service/ServiceServiceTest.java",
    "ABS-backend/src/test/java/abs/co/za/service/TimeSlotServiceTest.java",
    "ABS-backend/src/test/java/abs/co/za/service/UserServiceTest.java",
    "ABS_Frontend/src/App.vue",
    "ABS_Frontend/src/components/BookAppointment.vue",
    "ABS_Frontend/src/components/BranchView.vue",
    "ABS_Frontend/src/components/ForgotPassword.vue",
    "ABS_Frontend/src/components/HelloWorld.vue",
    "ABS_Frontend/src/components/HowItWorks.vue",
    "ABS_Frontend/src/components/Landing.vue",
    "ABS_Frontend/src/components/Login.vue",
    "ABS_Frontend/src/components/Profile.vue",
    "ABS_Frontend/src/components/Signup.vue",
    "ABS_Frontend/src/components/ViewMyAppointments.vue",
    "ABS_Frontend/src/main.ts",
    "ABS_Frontend/src/services/api.ts",
    "ABS_Frontend/src/services/auth.ts",
    "ABS_Frontend/src/services/router.ts",
    "ABS_Frontend/vite.config.ts",
]

processed = 0
skipped = 0

for rel in files:
    path = os.path.join(REPO, rel)
    if not os.path.exists(path):
        print(f"SKIP (not found): {rel}")
        skipped += 1
        continue
    ext = os.path.splitext(rel)[1]
    with open(path, 'r', encoding='utf-8') as f:
        content = f.read()
    original = content
    if ext in JAVA_TS_EXTS:
        content = remove_java_ts_comments(content)
    elif ext in VUE_EXTS:
        content = process_vue(content)
    else:
        print(f"SKIP (unknown ext): {rel}")
        skipped += 1
        continue
    content = clean_blank_lines(content)
    if content != original:
        with open(path, 'w', encoding='utf-8') as f:
            f.write(content)
        print(f"CLEANED: {rel}")
        processed += 1
    else:
        print(f"NO CHANGE: {rel}")

print(f"\nDone. {processed} files cleaned, {skipped} skipped.")
