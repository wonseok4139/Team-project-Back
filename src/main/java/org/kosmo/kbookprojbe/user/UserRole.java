package org.kosmo.kbookprojbe.user;

public enum UserRole {
	MASTER(0, "ROLE_MASTER"),
	ADMIN(1, "ROLE_ADMIN"),
	USER(2, "ROLE_USER");

	private final int code;
	private final String roleName;

	UserRole(int code, String roleName) {
		this.code = code;
		this.roleName = roleName;
	}

	public int getCode() {
		return code;
	}

	public String getRoleName() {
		return roleName;
	}

	// static 메서드에서도 UserRole로 참조 변경
	public static String getRoleNameByCode(int code) {
		for (UserRole r : values()) {
			if (r.code == code) return r.roleName;
		}
		return USER.roleName; // 기본 USER
	}
//	public static String getRoleName(int code) {
//		for (Role r : values()) {
//			if (r.code == code) return r.roleName;
//		}
//		return USER.roleName; // 기본 USER
//	}
}
