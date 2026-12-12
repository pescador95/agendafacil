import {MIN_LENGHT_PASS, MIN_LENGHT_USERNAME} from './enums/enums.js'

const comparePasswords = (password, confirmpassword) => {
    return password.localeCompare(confirmpassword)
}

const verifyMinLengthPass = (password) => {
    return !password || password.length < MIN_LENGHT_PASS
}

const isValidEmail = (email) => {
    const emailRegex =
        /^[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9-]+(?:\.[A-Za-z0-9-]+)*\.[A-Za-z]{2,}$/
    return emailRegex.test(email)
}

const isValidLogin = (login) => {
    return login.length >= MIN_LENGHT_USERNAME
}

export {verifyMinLengthPass, comparePasswords, isValidEmail, isValidLogin}
