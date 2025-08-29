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

async function register(formData) {
  try {
    const response = await fetch(
      `${import.meta.env.VITE_APP_URL}/registers`,
      {
        method: "POST",
        body: formData,
      }
    );

    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`);
    }

    return await response.text(); // or .json() if backend returns JSON
  } catch (error) {
    console.error("Register error:", error);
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
        message: (response.status === 400 || response.status === 401) ? "Email or Password is incorrect." : "There is a problem. Please try again later."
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
      message: "There is a problem. Please try again later."
    };
  }
}

export {activateEmail, loginUser, register}
