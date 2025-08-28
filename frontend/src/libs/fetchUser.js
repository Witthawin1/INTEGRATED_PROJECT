const activateEmail = async (token) => {
try {
    const response = await fetch(`${import.meta.env.VITE_VERIFY_URL_2}/users/verify-email?token=${token}`, {
      method: "GET",
    });
    return response;
  } catch (error) {
    throw error;
  }
}

const loginUser = async (email, password) => {
  try {
    const response = await fetch(`${import.meta.env.VITE_VERIFY_URL_2}/users/authentications`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "Accept": "application/hal+json"
      },
      body: JSON.stringify({ email, password })
    });

    if (!response.ok) {
      return {
        success: false,
        status: response.status,
        message: response.status === 401 ? "Invalid email or password." : "Something went wrong."
      };
    }
    const data = await response.json();
    return {
      success: true,
      data
    };
  } catch (error) {
    return {
      success: false,
      status: 0,
      message: "Network error. Please try again."
    };
  }
}

export {activateEmail, loginUser}
