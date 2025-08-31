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

    return await response.text()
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
      let message = "There is a problem. Please try again later.";
      if (response.status === 400 || response.status === 401) {
        message = "Email or Password is incorrect.";
      } else if (response.status === 403) {
        message = "You need to activate your account before signing in.";
      }

      return {
        success: false,
        status: response.status,
        message
      };
    }

    const data = await response.json();
    localStorage.setItem("access_token", data.access_token);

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
};

// const fetchUser = async (id) => {
//   const token = localStorage.getItem("access_token")
//   if (!token) {
//     return { success: false, message: "No access token found. Please login first." }
//   }

//   try {
//     const response = await fetch(`${import.meta.env.VITE_VERIFY_URL_2}/users/${id}`, {
//       method: "GET",
//       headers: {
//         "Content-Type": "application/json",
//         "Accept": "application/hal+json",
//         "Authorization": `Bearer ${token}`
//       }
//     })

//     if (!response.ok) {
//       return {
//         success: false,
//         status: response.status,
//         message: response.status === 404 ? "User not found." : "Failed to fetch user."
//       }
//     }

//     const data = await response.json()
//     return { success: true, data }
//   } catch (error) {
//     return {
//       success: false,
//       status: 0,
//       message: "There is a problem. Please try again later."
//     }
//   }
// }

// const loginAndFetchUser = async (email, password) => {
//   const loginResult = await loginUser(email, password)
//   if (!loginResult.success) return loginResult
//   const userId = loginResult.data.userId
//   const userResult = await fetchUser(userId)

//   if (!userResult.success) return userResult

//   return {
//     success: true,
//     loginData: loginResult.data,
//     userData: userResult.data
//   }
// }

export {activateEmail, loginUser, register}
